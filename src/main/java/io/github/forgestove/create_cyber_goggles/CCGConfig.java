package io.github.forgestove.create_cyber_goggles;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.TooltipFlagType;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.TooltipTheme;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.CommonUtil;
import io.github.forgestove.flexconfig.api.ConfigType;
import io.github.forgestove.flexconfig.api.annotation.Category;
import io.github.forgestove.flexconfig.api.annotation.ColorValue;
import io.github.forgestove.flexconfig.api.annotation.Condition;
import io.github.forgestove.flexconfig.api.annotation.Config;
import io.github.forgestove.flexconfig.api.annotation.OnChange;
import io.github.forgestove.flexconfig.api.annotation.Range;
import io.github.forgestove.flexconfig.api.annotation.WarnCheat;
import io.github.forgestove.flexconfig.api.registration.ConfigChangeHandler;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
@Config(value = CCG.ID, type = ConfigType.CLIENT)
public class CCGConfig {
	@Category public Goggles goggles = new Goggles();
	@Category public Tooltip tooltip = new Tooltip();
	@Category public UI ui = new UI();
	@Category public Outliner outliner = new Outliner();
	@Category public Schematic schematic = new Schematic();
	@Category
	@Condition("simulated")
	public Aeronautics aeronautics = new Aeronautics();
	@Category public Requests requests = new Requests();
	@Category public RecipeViewer recipeViewer = new RecipeViewer();
	@Category public Contraption contraption = new Contraption();
	@Category public Wrench wrench = new Wrench();
	@Category public ChainConveyor chainConveyor = new ChainConveyor();
	@Category public Misc misc = new Misc();
	public static class Goggles {
		public boolean enhancedInfo = true;
		public boolean hideStaticKineticInfo = false;
		public boolean fluidTransport = true;
		public boolean fluidTankThroughput = true;
		public boolean onlyOnWithGoggles = true;
		public boolean betterStoreInfo = true;
		public boolean betterFactoryGauge = true;
		public boolean enableKineticEffect = true;
		public boolean disableInScreenGoggles = true;
		public boolean canRenderOnValueBox = false;
		public boolean enableFadeOut = true;
		public boolean preciseNumber = true;
		@Range("[0,)") public int maxFractionDigits = 2;
		@Category public GameMode gameMode = new GameMode();
		public static class GameMode {
			public boolean enableGoggles = true;
			public boolean enableInSurvival = true;
			public boolean enableInCreative = true;
			public boolean enableInSpectator = true;
			public boolean enableInAdventure = true;
		}
	}
	public static class Tooltip {
		public boolean extraItemTooltip = true;
		public boolean fanProcessing = true;
		public boolean container = true;
		public List<String> containerBlacklist = new ArrayList<>();
		public boolean chute = true;
		public boolean fluidContainer = true;
		public List<String> fluidContainerBlacklist = new ArrayList<>();
		public boolean clipboard = true;
		public boolean map = true;
		public boolean toolbox = true;
		public boolean enderChest = true;
		public boolean goggles = true;
		public boolean backtank = true;
		public boolean brassTunnel = true;
		public boolean divingBoots = true;
		public boolean wrench = true;
		public boolean linkedController = true;
		public boolean listFilter = true;
		public boolean attributeFilter = true;
		public boolean packageItem = true;
		public boolean packageEntity = true;
		public boolean packager = true;
		public boolean placard = true;
		public boolean itemEntity = true;
		public boolean deployer = true;
		public boolean depot = true;
		public boolean tableCloth = true;
		public boolean redstoneRequester = true;
		public boolean stockTicker = true;
		public boolean crushingController = true;
		public boolean millstone = true;
	}
	public static class UI {
		public boolean renderItemOverlay = true;
		public Point overlayPos = new Point();
		public TooltipFlagType tooltipFlagType = TooltipFlagType.Default;
		public TooltipTheme tooltipTheme = TooltipTheme.Default;
		public boolean useCustomColor = false;
		@ColorValue(true) public int backgroundColor = 0x00000000;
		@ColorValue(true) public int borderTopColor = 0x00000000;
		@ColorValue(true) public int borderBottomColor = 0x00000000;
		@Condition("jade") public boolean jadeTakeover = false;
		public boolean enableCreateStyleStackCount = false;
		@ColorValue(true) public int countOutlineColor = 0xFF383838;
	}
	public static class Outliner {
		public boolean renderAnalogBox = true;
		public boolean betterLine = true;
		@Range("[0,)") public int delayRenderDuration = 60;
		@ColorValue public int outColor = 0xDDC166;
		@ColorValue public int inColor = 0x7FCDE0;
		public boolean rainbowDebug = false;
	}
	public static class Schematic {
		@Category public Preview preview = new Preview();
		@Category public Image image = new Image();
		@Category public DraftingView draftingView = new DraftingView();
		public boolean truncateSchematicName = true;
		public boolean fixSchematicName = true;
		public boolean recursiveSchematicScan = true;
		public static class Preview {
			public boolean previewEnabled = true;
			public boolean tooltipPreview = true;
			public boolean alwaysTooltipPreview = true;
			@Range("[1,)") public int maxBlockVolume = 216000;
			@Range("[48,512]") public int sidePanelWidth = 156;
			@Range("[48,512]") public int maxHeight = 156;
			@Range(value = "[0,5000]", slider = true) public int loadDelayMs = 0;
			@Range(value = "[0.5,3]", slider = true) public float defaultZoom = 1F;
			@Range("[-180,180]") public float defaultYaw = 45F;
			@Range("[-90,90]") public float defaultPitch = 30F;
		}
		public static class Image {
			@Range("[64,8192]") public int defaultWidth = 1024;
			@Range("[64,8192]") public int alternateWidth = 2048;
			@Range(value = "[1,4]", slider = true, step = 1) public int defaultAntialiasing = 2;
			public boolean usePreviewRotation = true;
		}
		public static class DraftingView {
			public boolean draftingViewEnabled = false;
			@Range(value = "[0,1]", slider = true) public double paletteOffset = 0.25;
			public boolean pixelate = true;
			@Range(value = "[1,16]", slider = true) public double pixelScale = 4;
			@ColorValue public int lineColor = 0x2E3032;
			@ColorValue public int lineShadowColor = 0x696965;
		}
	}
	public static class Aeronautics {
		public boolean navigationDistance = true;
		public boolean alwaysShowMass = false;
		public boolean alwaysShowFriction = false;
		public boolean liftLimitOfHandleRange = false;
		public boolean customHandleMoveSublevelKey = false;
		@WarnCheat public boolean alwaysAllowRidingRope = false;
		@Category public ForceOverlay forceOverlay = new ForceOverlay();
		public static class ForceOverlay {
			public boolean enableForceOverlay = true;
			public boolean hudPanelEnabled = true;
			public Point forceOverlayPos = new Point();
			public boolean useWorldLabels = true;
			@Range("[0,10]") public double worldLabelScale = 1.0;
			@Range("[0,)") public double clusterAngleRadians = 0.1;
			@Range("[1,512]") public int maxClustersPerGroup = 128;
			@Range("[0,1]") public double smoothingFactor = 0.5;
			@Range("[0,1]") public double gravityArrowFraction = 0.5;
			@Range("[1,)") public double arrowSaturation = 3;
			@Range("[0,)") public double minArrowLength = 0.1;
			@Range("[1,64]") public int targetingChunks = 4;
			@Range("[1,)") public int heartbeatIntervalTicks = 10;
			@Range("[0,)") public double minOverlayPixelSize = 0;
			public boolean showCenterOfMass = true;
			public boolean showGravity = true;
			public boolean showDrag = true;
			public boolean showLevitation = true;
			public boolean showBalloonLift = true;
			public boolean showPropulsion = true;
			public boolean showLift = true;
			public boolean showMagneticForce = true;
		}
	}
	public static class Requests {
		public boolean allowLargeCrafting = true;
		public boolean quickRequestActions = true;
		public boolean removeRequestLimit = true;
		public boolean expressionInput = true;
		public boolean multiplyAllValues = true;
		public boolean abbreviateCounts = true;
		public boolean autoReplenishStock = true;
		public List<String> replenishTypeOrder = new ArrayList<>(List.of(
			"create:crushing",
			"create:milling",
			"create:cutting",
			"create:pressing",
			"create:compacting",
			"create:mixing",
			"create:splashing",
			"create:haunting",
			"create:deploying",
			"create:item_application"
		));
		@WarnCheat public boolean removeMechanicalArmLimit = false;
		@WarnCheat public boolean removePackagePortDownLimit = false;
	}
	public static class RecipeViewer {
		public boolean redstoneRequesterJEIRequest = true;
		public boolean showScrapContent = true;
		public boolean optimizeRecipeProcessing = true;
	}
	public static class Contraption {
		public boolean fixContraptionRender = true;
		public boolean selectContraptionBlock = true;
		public boolean jadeContraptionCoordinates = true;
		public boolean jadeContraptionStorage = true;
		public boolean allowSneakWalkOnContraption = true;
		public boolean followContraptionRotation = true;
	}
	public static class Wrench {
		public boolean betterEncasedCogwheel = true;
		public boolean betterEncasedPipe = true;
		public boolean betterChassis = true;
		public boolean alwaysShowScrollValue = true;
		public boolean leftClickFastDismantle = true;
		public boolean removeCooldown = true;
		@WarnCheat public boolean alwaysAllowRotating = true;
		@WarnCheat public boolean enchancedRotationMenu = false;
	}
	public static class ChainConveyor {
		@WarnCheat public boolean alwaysAllowRidingChain = false;
		public boolean preventFalling = false;
		@WarnCheat public boolean enhancedConnection = true;
		public boolean cardBoardedYourself = false;
	}
	public static class Misc {
		public boolean infEditBoxLength = false;
		public boolean removeCardboardOverlay = true;
		public boolean removeNetheriteFirstPerson = false;
		public boolean preventSelectionDiscard = true;
		public boolean preventAutoCloseFilter = false;
		public boolean allowDivingBoot = true;
		public boolean fixGuiBlockPreview = true;
		@WarnCheat public boolean removeTrainDamage = false;
		@WarnCheat public boolean enableNegativeInfThrottle = false;
		public boolean forcedBackend = false;
		public boolean nbtFix = false;
		@OnChange(SoundReloadHandler.class)
		@Range(value = "[255,8191]", slider = true, step = 128)
		public int soundPoolLimit = 255;
	}
	public static class SoundReloadHandler implements ConfigChangeHandler {
		@Override
		public void onChange(Object oldValue, Object newValue) {
			if (CommonUtil.isClient()) ClientUtil.mc.getSoundManager().reload();
		}
	}
}
