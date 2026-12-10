package velrondevs.botania.common.item.equipment.tool.terrasteel;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import org.jetbrains.annotations.NotNull;

import velrondevs.botania.common.item.equipment.tool.elementium.ElementiumShearsItem;
import velrondevs.botania.common.lib.LibItemNames;

public class TerrasteelShearsItem extends ElementiumShearsItem {

	private final int range;
	private final int perPulse;

	public TerrasteelShearsItem(Properties props, int range, int perPulse) {
		super(props, LibItemNames.TERRASTEEL_INGOT, LibItemNames.ELEMENTIUM_INGOT, LibItemNames.MANASTEEL_INGOT);
		this.range = range;
		this.perPulse = perPulse;
	}

	@Override
	public void onUseTick(Level world, @NotNull LivingEntity living, @NotNull ItemStack stack, int count) {
		if (!(world instanceof ServerLevel level) || count == getUseDuration(stack, living) || count % 5 != 0) {
			return;
		}

		int sheared = 0;
		AABB area = new AABB(living.position(), living.position()).inflate(range);
		for (Entity entity : level.getEntitiesOfClass(Entity.class, area, Shearable.class::isInstance)) {
			if (sheared >= perPulse || stack.isEmpty()) {
				break;
			}
			Shearable shearable = (Shearable) entity;
			if (shearable.readyForShearing()) {
				shearable.shear(level, living.getSoundSource(), stack);
				stack.hurtAndBreak(1, living, living.getUsedItemHand().asEquipmentSlot());
				sheared++;
			}
		}
	}
}
