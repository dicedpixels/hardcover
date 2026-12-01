# Keyboard navigation in 26.4 snapshot 10

## Scope and source basis

This analysis targets `26.4-snapshot-10`, Fabric Loader `0.20.1`, and Fabric API `0.166.3+26.4`. The Minecraft findings come from the official client source for that exact version. Fabric findings come from `fabric-screen-api-v1 6.0.2+fd8b9c6be5`, which is the version pulled in by this project.

The main conclusion is that keyboard navigation is derived from the widget tree. Hardcover should make that tree match the visible layout and keep focused widgets alive across updates. Screen-level checks for a particular current widget, key, and destination widget should not be necessary.

## How vanilla navigation works

### Focus is a path through the widget tree

`ComponentPath` records a leaf widget and every container above it. `Screen.changeFocus` clears the old path and applies the new one. Each container then points to the child on the path, and the leaf receives focus.

Calling `setFocused` on an arbitrary widget is only safe when its real parent is updated at the same time. A focused flag without a matching parent path leaves keyboard dispatch and narration inconsistent. `ComponentPath.path(target, parent, grandparent, ...)` is the appropriate tool when the full path is known.

`ContainerEventHandler.keyPressed` sends keys to its focused child before `Screen.keyPressed` starts focus navigation. `AbstractButton` converts Enter, keypad Enter, and Space into `onPress(InputWithModifiers)`. `RecipeButton` additionally uses Ctrl plus selection to open its recipe overlay.

### Tab order uses groups, then insertion order

`ContainerEventHandler.handleTabNavigation` copies `children()` and performs a stable sort by `getTabOrderGroup()`. Navigation therefore follows:

1. Numeric tab-order group.
2. Insertion order within the same group.

Adding a widget at the right index matters when all groups are equal. Assigning groups is better for coarse screen-level ordering. Hardcover does not need to inspect the current and next widgets to implement this.

`AbstractContainerWidget.allowTabNavigationInside(false)` makes a container a single Tab stop while retaining arrow navigation among its children. Vanilla uses this for recipe grids, overlays, and slot groups. At the screen boundary, Tab clears focus and retries, which wraps navigation.

`TabNavigationBar` is also one Tab stop. Entering it focuses the selected tab. Ctrl+Tab, Ctrl+Shift+Tab, and number keys are handled by the bar itself.

### Arrow order uses rectangles

`ContainerEventHandler.handleArrowNavigation` uses `ScreenRectangle` geometry. It first considers direct children that overlap on the orthogonal axis and lie in the requested direction, sorted by distance along that axis. A fallback considers other children in that direction by squared distance.

Two details matter for Hardcover:

- A parent chooses among the rectangles of its direct children. It does not search arbitrary descendants when choosing the next container.
- `getBorderForArrowNavigation` delegates to the focused child where possible, so leaving a container can use the actual focused descendant's edge.

Moving a button without updating its parent or its container's bounds can make it visible but unreachable. Reparenting the button is usually cleaner than adding a key handler.

`AbstractWidget.nextFocusPath` rejects inactive widgets. `isActive()` includes visibility, so hidden controls are skipped during subsequent navigation. Changing visibility does not clear an existing focus reference.

### Recipe-book structure

The relevant vanilla hierarchy is:

```text
AbstractRecipeBookScreen
+-- SlotGroup instances
+-- RecipeBookComponent (tab-order group 0)
|   +-- TabNavigationBar
|   +-- search EditBox
|   +-- filter CycleButton
|   +-- RecipeBookPage
|       +-- ScrollableLayout.Container
|       |   +-- RecipeButton instances
|       +-- previous-page button
|       +-- next-page button
+-- RecipeBookToggleButton
```

The recipe grid and overlay disable Tab navigation inside themselves. Arrow keys move within their grids. When the overlay is visible, `RecipeBookComponent.getActiveChildren` inserts it immediately before `RecipeBookPage`, and the recipe grid becomes inactive.

`OverlayRecipeComponent` keeps arrow focus inside at its edges. Tab leaves and hides the overlay. Escape calls `RecipeBookComponent.closeOverlay`, which restores focus to the opening `RecipeButton` through `RecipeBookPage.focusRecipeButton`.

`RecipeBookPage.updateArrowButtons` already moves keyboard focus to the other arrow when the focused arrow becomes hidden. Any relocation must preserve this behavior against the arrow's new parent.

### Rendering and tooltips follow input mode

`AbstractWidget.isHovered()` is mouse state. `isHighlighted()` selects hover or keyboard focus according to the last input type. Custom button rendering should use `isHighlighted()` when vanilla would show either form of feedback.

`WidgetTooltipHolder` uses `BelowOrAboveWidgetTooltipPositioner` for a focused widget under keyboard input. Calling the low-level tooltip method with `DefaultTooltipPositioner` and mouse coordinates bypasses that behavior.

### Fabric API coverage

Fabric Screen API provides initialization, keyboard, and mouse events. `Screens.getWidgets` exposes a screen's renderable widget list. It does not provide a focus-graph API or access to the private child lists inside `RecipeBookComponent` and `RecipeBookPage`.

Fabric's `ButtonList.remove` updates the screen's renderable, narratable, child, and updatable lists, but does not clear focus. Vanilla `Screen.removeWidget` does clear direct focus. Post-init removal through `Screens.getWidgets` is therefore unsafe when the removed widget may already be focused.

Mixins remain necessary for nested recipe-book widgets. They should establish structure during initialization or wrap a specific vanilla operation. Fabric events are sufficient for state that must change before screen initialization.

## Feature audit and worktree changes

### Alternative recipe-book layout

Original problem:

- `RecipeBookPageMixin` moved the page arrows beside the search field but left them under `RecipeBookPage`.
- The arrows were outside the page's rectangle, while the search and filter controls were siblings of the page. Geometric navigation could not cross these container boundaries reliably.
- `RecipeBookComponentMixin.hardcover$arrowClick` invoked the arrows directly, bypassing normal parent focus handling.
- Vanilla's arrow visibility fallback called `RecipeBookPage.setFocused`, which was the wrong parent after relocation.

Implemented in this worktree:

- The arrows become direct children of `RecipeBookComponent` during `RecipeBookPage.init`. Their insertion order is search, filter, previous, next, recipe page.
- The special arrow mouse-click injector is removed. Normal `ContainerEventHandler` dispatch now handles clicking and focus.
- A chaining `@WrapOperation` in `alternativerecipebooklayout.RecipeBookPageMixin` redirects the two existing `updateArrowButtons` focus calls to `RecipeBookComponent` only while the alternative layout is active.
- `RecipeBookComponentAccessor` exposes the private child list. No screen-level key checks or destination-specific focus code are used.

This preserves vanilla page activation, narration, overlay handling, and arrow visibility logic.

### Creative tabs

Original problem:

- Every page change replaced both page buttons during their own `onPress` call.
- Mouse dispatch could then focus a detached button. `shouldTakeFocusAfterInteraction() == false` suppressed that symptom but did not repair keyboard focus.
- Keyboard activation left the component pointing at the old button.
- The buttons were appended after the recipe page despite being visually adjacent to the tabs.

Implemented in this worktree:

- Previous and next buttons are created once per `initVisuals` and retain their identities across tab-page changes.
- Child order is previous button, tab bar, next button, search, filter, recipe page. This matches their visual order and gives Tab a useful sequence. With the alternative layout enabled, its page arrows sit between the filter and recipe page.
- Only the immutable `TabNavigationBar` is rebuilt. Its existing selected-tab focus restoration remains, following vanilla's own rebuild pattern.
- Visibility updates move keyboard focus to the other page button or the selected tab when necessary. This happens in the update lifecycle, not in a key handler.
- Page buttons are hidden unless more than one page exists. Cycling still keeps both available at the ends.

### Recipe-book button and auto-close

Original problem:

- `ScreenEvents.AFTER_INIT` runs after vanilla has assigned initial focus.
- Removing the toggle through `Screens.getWidgets` could leave it focused and still able to receive keyboard input.
- Calling `button.onPress` with a synthetic mouse event after initialization could close the recipe book while the screen still pointed to its now-inactive component.

Implemented in this worktree:

- `ScreenEvents.BEFORE_INIT` closes the book before `AbstractRecipeBookScreen.init` and before initial focus. It closes any existing overlay, updates `ClientRecipeBook`, and sends the same `ServerboundRecipeBookChangeSettingsPacket` used by vanilla.
- `recipebookbutton.AbstractRecipeBookScreenMixin` wraps `addRenderableWidget` in `initButton`. When the toggle is disabled, the button object still satisfies vanilla's local setup code but is never added to the screen.
- The sprite-scanning accessor and synthetic `MouseButtonEvent` are removed.

### Alternative recipe button

Original problem: custom rendering and duplicate-recipe tooltips checked `isHovered()`, so keyboard focus had no equivalent feedback.

Implemented in this worktree: both checks use `isHighlighted()`. Vanilla overlay focus and focus trapping remain unchanged.

### Custom recipe tooltips

Original problem: `Tooltips.show` always used mouse coordinates and `DefaultTooltipPositioner`, including for keyboard-focused recipes.

Implemented in this worktree: the helper receives the widget and uses `BelowOrAboveWidgetTooltipPositioner` under the same focus and input conditions as `WidgetTooltipHolder`. This covers both alternative overlay buttons and ungrouped recipe tooltips.

### Recipe pinning

Original problem: `PinnedRecipes.click` accepted only a left `MouseButtonEvent`, although both recipe button types already route keyboard activation through `onPress(InputWithModifiers)`.

Implemented in this worktree:

- The shared activation path accepts left-click or `KeyEvent.isSelection()` while the pin key is held.
- Recipe and overlay narration append a translated pinned state.
- The configuration text mentions keyboard activation.

No new screen key handler is needed.

### Search operators and expanded search

Expansion can remain mouse-only. Keyboard users do not need a separate expansion operation, but their controls must remain available.

The remaining issue is mixed input. Expansion hides the filter and, in the alternative layout, the page arrows. If a mouse user expands search and then switches to the keyboard, those controls remain hidden after focus leaves the search field.

The fix should restore these controls before keyboard traversal. Collapsing an already expanded field at that point is sufficient; expansion does not need to follow keyboard focus. Restoration must happen before the parent builds its navigation candidates, or the current traversal can skip the restored controls.

Expansion state and geometry should also move into per-component state when this is fixed. They are currently static despite belonging to one recipe-book component.

### Pinned and recent recipe reordering

Original problem: `RecipeBookPage` reuses its `RecipeButton` objects, which preserves widget identity but not logical recipe identity. Pinning or crafting could reorder collections while a focused button stayed at the same grid index and started representing a different recipe.

Implemented in this worktree:

- A chaining `@WrapMethod` around `RecipeBookPage.updateCollections` captures the keyboard-focused grid collection before reordering.
- The same collection is found by identity afterward. Its page is calculated from `buttons.size()`, so the vanilla and alternative page sizes both work.
- The page refreshes only when the collection moves to another page. `focusRecipeButton` restores the grid focus path only when the collection moves to a different button, avoiding redundant focus narration.
- A visible overlay's opener is also moved to the button representing the same collection, so closing the overlay returns to that recipe.
- Tab changes with `resetPage == true`, mouse-driven grid updates, and configurations without pinned or recent recipes retain their existing behavior.
- If filtering removes the collection, the existing vanilla focus behavior is retained.

### Features without a structural navigation conflict

- Centered inventory changes geometry but retains vanilla ownership and tab groups.
- Mouse-wheel scrolling uses the same page navigators as button activation. Stable page-button identities also cover wheel-driven tab rebuilds.
- Cycling navigation works through the existing arrow buttons. The alternative-layout reparenting keeps vanilla's focus fallback intact.
- Quick crafting already runs through recipe activation and does not alter focus.
- Bounce animation, recipe unlocking, search filtering, and recent-recipe sprites do not change the focus graph.
- Ungrouped recipes retain the vanilla grid. Their custom tooltip positioning is fixed as described above.

## Rules for future changes

1. Give every interactive control a real parent whose child list is used for navigation.
2. Insert children in visual order within a tab-order group. Use explicit groups for larger screen regions.
3. Keep a control alive when its own activation rebuilds surrounding content.
4. If replacement is unavoidable, capture logical focus before mutation and apply a complete `ComponentPath` afterward.
5. Treat `setVisible(false)` and removal as focus-state changes when the control can be focused.
6. Use `InputWithModifiers` for behavior shared by mouse and keyboard activation.
7. Use `isHighlighted()` for rendering that should respond to either hover or keyboard focus.
8. Keep tooltip positioning and narration consistent with the input mode.
9. Prefer MixinExtras chaining injectors and narrow accessors. Avoid `@Overwrite`, non-chaining redirects, global key dispatch, and widget-pair special cases.
10. Confirm injection targets against snapshot 10 bytecode, especially synthetic inner-class constructors and inherited generic methods.

## Verification matrix

Compile and runtime mixin audit should be followed by keyboard-only checks in crafting, inventory, and furnace screens:

- Open with the book visible and hidden, with the toggle disabled, and with auto-close enabled. Confirm that initial focus is visible and activation does not invoke a removed toggle.
- Traverse forward and backward with Tab. Check previous, selected tab, next, search, filter, recipe grid, and page arrows in the configurations that enable them.
- Move with arrows between search, filter, page arrows, recipe grid, inventory slots, crafting input slots, and furnace input slots. Test both directions.
- Activate every page arrow at the first and last page with cycling on and off. Confirm that focus never remains on a hidden or detached control.
- Change creative tab pages using Enter, Space, mouse click, and the wheel. Continue with keyboard navigation after each method.
- Open an overlay with Ctrl+Enter, traverse its edges, leave with Tab, and close with Escape. Confirm that focus returns to the opening recipe.
- Pin with the configured key plus Enter in the grid and overlay. Confirm that reordering preserves the focused collection, including across pages, and that closing an overlay returns to that collection.
- Focus alternative and ungrouped recipe buttons without moving the mouse. Confirm highlight feedback and tooltip placement.
- Expand search with the mouse, then switch to the keyboard. Confirm that the filter and page arrows are restored before forward and backward traversal.
- Resize the window while each region is focused and repeat the relevant checks.

The worktree changes establish the structural fixes, but interactive navigation and narrator behavior still require this runtime matrix.

`compileJava`, `build`, client startup, and the full Mixin audit pass in this worktree. The client reached the title screen and closed cleanly. No interactive navigation or narrator verification has been performed.
