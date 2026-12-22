# 1.20.1 Forge -> 1.21.1 NeoForge: things that bit us

## Registration
- `DeferredRegister.Blocks/Items` (`createBlocks`, `createItems`), `DeferredBlock`/`DeferredItem`/`DeferredHolder`; `registerSimpleBlockItem`.
- `RegistryObject`, `ForgeRegistries`, `net.minecraftforge.*` are gone. The mod class takes `IEventBus` in its constructor.
- `new ResourceLocation(a, b)` -> `ResourceLocation.fromNamespaceAndPath(a, b)`.
- Spawn eggs: `DeferredSpawnEggItem`. Attributes: `EntityAttributeCreationEvent` (attributes are holders now).
- Client registrations use `@EventBusSubscriber(bus = MOD, value = Dist.CLIENT)` with `EntityRenderersEvent.RegisterRenderers/RegisterLayerDefinitions`.

## Blocks and items
- `Properties.copy` -> `ofFullCopy`. `StairBlock(BlockState, Properties)`. Buttons/plates/doors/gates take a `BlockSetType`/`WoodType` first.
- `GlassBlock` -> `TransparentBlock`; `SandBlock` -> `ColoredFallingBlock(ColorRGBA, props)`. `BushBlock` needs `codec()`.
- `use` is split: `useItemOn` returns `ItemInteractionResult`. Plant checks: `canSustainPlant` returns `TriState`.
- Strip/shear behaviour: `getToolModifiedState(state, context, ItemAbility, simulate)` and `ItemAbilities.*`.
- Food: `FoodProperties.Builder().nutrition().saturationModifier()`, `usingConvertsTo`; glint: `DataComponents.ENCHANTMENT_GLINT_OVERRIDE`.

## Entities
- `defineSynchedData(SynchedEntityData.Builder)`; size via `getDefaultDimensions(Pose)`; `Entity.hurt` overrides changed.
- Effects are holders: `MobEffects.WITHER` works directly in `new MobEffectInstance(...)`.
- Access transformer: `src/main/resources/META-INF/accesstransformer.cfg` (used for `Creeper.explosionRadius`).
- `FallingBlockEntity`, `convertTo(type, transferInventory)`, `EntityTickEvent.Post`, `LivingChangeTargetEvent` are the 1.21 / NeoForge names used.

## Rendering
- `ModelPart.render(PoseStack, VertexConsumer, light, overlay, int argb)`: the four colour floats became one int
  (`FastColor.ARGB32.color(a, r, g, b)`). `VertexConsumer.vertex(...).endVertex()` chains are gone (the old tractor beam code was dropped for that reason).
- `renderSingleBlock(state, stack, buffer, light, overlay)` for block clusters.

## Data
- Folders are singular: `recipe/`, `loot_table/`, `tags/block`, `tags/item`. Recipe results use `"id"`. `forge:` tags -> `c:`.
- Loot: `looting_enchant` -> `enchanted_count_increase`; `random_chance_with_looting` -> `random_chance_with_enchanted_bonus`; match_tool enchantment predicates moved under `predicates`.

## Datapack/asset gotchas
- A CubeListBuilder with ~28,000 `addBox` calls cannot be one Java method. Use `MassModelData` + the recorded `.txt` files.

## NeoForge event hooks added during the port

- `RegisterCommandsEvent` is fired on `NeoForge.EVENT_BUS`; an `@EventBusSubscriber` on the default game bus can register Brigadier commands through `getDispatcher()`.
- `RenderLivingEvent.Post` is a client-side game-bus event and exposes the entity, renderer, pose stack, buffer source, packed light and partial tick. The renderer's posed model can be drawn with the 1.21.1 `renderToBuffer(PoseStack, VertexConsumer, int, int, int)` overload.
