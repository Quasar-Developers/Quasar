# Quasar Registration API

Quasar uses a custom registry API to simplify locating and using content.
All the classes related to it lie in 
`quasar-core/net.quasarmc.quasar.api.registration` and can be used in any
Quasar addon.

## Creating Custom Registries

Addons can create their own registries through three means:
- Implementing `ICustomRegistry`
  - You should not need to do this for the vast majority of cases, the other
    API registry classes should handle your needs.
- Extending `BaseCustomRegistry`
  - `BaseCustomRegistry` is the base class that all API registries are built off of.
    It does nothing except for implement `ICustomRegistry`
- Extending `SimpleCustomRegistry`
  - `SimpleCustomRegistry` provides helper methods for registering hardcoded
    content and automatically handles `RegistrationEvent`s. This is the 
    preferred method for most registries. 

`SimpleCustomRegistries` require you to register their event listeners by
calling `registerEventHandlers` with your addon's `Plugin` class. You can
register hardcoded values by calling `registerHardcoded` within your custom
registry class. The values provided by the lambdas will be automatically
added to them when it is reloaded.

In all cases, you will have to make the registry known to the Quasar API
by handling the `RegistryRegistrationEvent` and registering your registry
to the root registry.

Once all the data has been loaded into a registry, the registry manager
executes the `freeze` method on each registry. Registries can use this to
process registered data. Registries are frozen after their dependencies, so
any required data should be available to them.

Registries do not participate in reloads initiated after the initial registry
reload during the Quasar API startup unless they also implement the
`IReloadableCustomRegistry` interface and they *do not* implement the
`IManagedCustomRegistry` interface. If a registry does not implement the
reloadable registry interface, you must check that the `init` field in the
registration event is true before mutating it. `RegistrationEvent.register`
automatically handles this for you, so prefer it over mutating registries
directly.

## Adding Objects to Custom Registries

Addons can add objects to custom registries through two means:
- Handling the `RegistrationEvent`
- Using a `HardcodedCustomResourceLoader`

`HardcodedCustomResourceLoader`s automatically handle `RegistrationEvent`s
and work the same way that a `SimpleCustomRegistry` does, just outside a custom
registry class.

## Using Registered Resources

Holding references to registered resources directly means that your code will
break when custom registries are reloaded. Instead, you should use a
`CustomResourcePointer`, which will automatically fetch the correct object
from the registry for you.

## Custom Registry Tags

Addons can group data in registries using registry tags. Tags are addressed
with namespaced keys just like regular registry values, however, it is preferred
that you use the more maintainable `CustomTagPointer` type when possible to
simplify code and avoid typos.

Quasar's tags do not work the same way as vanilla Minecraft's tags. Notably,
Quasar does not store the order in which members are added to tags, so using tags
to do things like define the order in which enchantments are displayed is not
possible. This was done to improve performance for the vast majority of non-ordered
tags, which are primarily used for `contains` operations. As with registry values,
only the pointers to the tags created by hardcoded registry loaders exist during
registration. Tags are computed by the registry singletons when they are frozen.

Tags can be created or edited with a `HardcodedCustomRegistryLoader` using
the `modifyTag` function, which returns a pointer to the tag. `modifyTag` accepts
a lambda which allows you to add members with the `member` and `memberRaw`
functions and copy data from other tags using the `reference` and `referenceRaw`
functions.

Tags can be checked by either calling `contains` on the pointer or using the
kotlin `in` syntax against the pointer. Members of a tag can be fetched using
the tag pointer's `get` function. A namespaced key to a tag can be checked
by calling `checkTag` and `getTagFlat`(`orNull`) on the tag's registry, but this
should be avoided when possible to avoid making mistakes.

## Registries managed by game systems

Sometimes, it may be necessary for a registry to ignore the normal registry
lifecycle and load/reload data at a different time. For example, the custom
registry registry needs to load all of its data before every other registry
so that the registry manager can find the registries it manages. A registry
can implement `IManagedCustomRegistry` in order to signal to the registry
manager that it should not interfere with its lifecycle.
