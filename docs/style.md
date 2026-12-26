# Quasar Style Guide

> [!CAUTION]
> work in progress (TODO(XWH)) \
> lets try to keep this up to date. okay?

## Codebase Organization

- All Quasar-specific packages should be within the prefix `net.quasarmc.quasar`.
- Features should be broken into separate packages based off what they do, rather
  than what they are: `net.quasarmc.quasar.[addon].[feature].[featureclasses]`.
  - Components of large features should be broken into smaller sub-feature packages.
  - Classes within features should be organized into packages based on what they
    are: `[feature].item.[item]`, `[feature].block.[block]`, etc.
  - Completely new "types" of classes should be placed in the feature directory
    itself: `[feature].ICustomRegistry`, `feature.CustomItem`, etc.

## Naming Conventions

- Classes should end with a prefix based off of the "category" of types they are
  part of, for example: `NavigationWandItem`, `CustomItemRegistry`, etc.
- Interface names should start with a capital `I`.
- Generic parameter names should start with a capital `T` and describe their purpose.
  - Avoid one letter parameter names like `T`

## Code Conventions

### Top-Level File Organization

- Top-level structures should be placed in the following order:
  - Imports
  - Global variables
  - Public functions
  - Public classes
  - Private functions
  - Private classes
- Imports should be removed when no longer needed.
- Avoid global variables in favor of using objects instead.

### Class Organization

- Class members should be placed in the following order:
  - Public properties
  - Private properties
  - Public functions
  - Private/protected functions
  - Public member classes
  - Private member classes
- In large classes, closely-related members should be grouped together. Members
  inside a group should follow the aforementioned organization, even if the group
  itself does not. 
  - Large groups should be surrounded by region comments in the following format.
    
    ```kotlin
    //#region <group description>
    
    // code
    
    //#endregion
    ```
- Unless an expression-style member function consists of a single call to another
  similar function (such as an overload,) it should have its type explicitly specified
  to avoid accidentally changing it.

  ```kotlin
  // good
  fun add(a: Int, b: Int): Int
    = a + b
  fun addOne(a: Int)
    = add(a, b)
  
  // bad
  fun doThing(a: Any, b: Any): Any
    = /* ... */
  fun doUnrelatedThing(a: Any, b: Any, c: Any)
    = doThing(a, b.idk(c))
  ```

### Code Style

- Avoid heavily nested blocks when possible. If an entire method or block would
  be within a sub-block, invert the condition of the sub-block's statement and replace
  with a return or break.

  ```kotlin
  if (!condition)
    return
  
  // rest of code
  ```
  ```kotlin
  while (condition) {
    if (shouldBreak)
        break
  
    // rest of code
  }
  ```
- Single line if statements with a single block and no else/else-if chain should be
  placed on the following line without braces.

  ```kotlin
  if (whatever)
    doThing()
  ```
- Long if statements should be broken into multiple line, with each new line starting
  after the `&&` or `||`. If a if statement contains many or expressions, multiple parts
  of an and expression can be kept on the same line. Long if statements should end with a
  block, even if no else/else-if statements follow.

  ```kotlin
  if (
    condition1 ||
    condition2 ||
    condition3 && condition4 ||
    condition5
  ) {
    doThing()
  }
  ```
- Blocks should not contain extra whitespace between its start and end and the code inside
  it.

  ```kotlin
  // do not do this
  {
  
    // code
  
  }
  ```
- Blocks should start on the same line as the structure or statement that they are attached
  to. If a block follows a set of arguments that have been split across multiple lines, the
  closing parenthesis and open brace should be placed on the same line.

  ```kotlin
  class Class (
    val property: Int
  ) {
    val member = 0
  }
  ```
