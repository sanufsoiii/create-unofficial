# 6.0.10.1 hotfix sources

The 6.0.10.1 release is the published 6.0.10 jar with these classes recompiled (decompiled from that jar,
intermediary names) because the current source tree differs from what was published:

- `KnockbackPacket` + `KnockbackPacketClient`: client-only code moved out so dedicated servers can load `AllPackets`.
- `CommonEvents`: the client-only `ChainConveyorConnectionHandler` is only registered on the client.
- `GuiGameElement`: GUI block previews (JEI sequenced assembly etc.) render at full brightness instead of black.

# 6.0.10.2

- `GuiGameElement`: a block with no baked model (some mods/model loaders in large packs) draws the missing model instead of crashing the Create menu (#2).
- `LazyFluidRenderHandler` (in the bundled registrate_fabric jar): Create fluids fill their sprites from the block atlas on demand, so mods that read them early (Moonlight/Supplementaries soft fluids) no longer get nulls and fail to load the world (#3). `FluidBuilder.class` is the published class with its one `SimpleFluidRenderHandler` reference switched to this class in the constant pool.

# 6.0.10.3

Built from the published 6.0.10.2 jar, replacing only these classes (intermediary names, as in the
published jar):

- `EntityMixin` (in the bundled porting_lib_ufo jar): reads the `dimensions` field in the `Entity.<init>`
  hook instead of calling the virtual `getDimensions()`. The virtual call runs before subclass fields exist
  and crashed with Additional Entity Attributes (#5).
- `AllFluids` + `CreateFluidRenderHandler` (new): Create's own render handler replaces Registrate's for
  potion, tea, honey and chocolate, so a separately installed registrate-fabric cannot leave Moonlight with
  null sprites (#3).
- `LazyFluidRenderHandler` (in the bundled registrate_fabric jar) + `FluidData`: on-demand block-atlas
  lookup and placeholder sprites carrying the real texture ids until the atlas is stitched.
  `FluidBuilder` from 6.0.10.2 already points at this class.
- `GuiGameElement`: the 6.0.10.2 missing-model fallback is still present in the 6.0.10.2 base class
  (`ModelManager.getMissingModel()`); no further change was needed for #2.

The base jar's cardboard armor classes and all other entries are kept byte-for-byte; only the classes
listed above (plus the root `fabric.mod.json` version) differ from 6.0.10.2.
