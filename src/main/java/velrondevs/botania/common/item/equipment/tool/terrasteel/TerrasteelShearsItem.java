package velrondevs.botania.common.item.equipment.tool.terrasteel;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import org.jetbrains.annotations.NotNull;

import velrondevs.botania.common.item.equipment.tool.elementium.ElementiumShearsItem;
import velrondevs.botania.registry.BotaniaItems;

public class TerrasteelShearsItem extends ElementiumShearsItem {

	private final int range;
	private final int perPulse;

	public TerrasteelShearsItem(Properties props, int range, int perPulse) {
		super(props);
		this.range = range;
		this.perPulse = perPulse;
	}

	@Override
	public void onUseTick(Level world, @NotNull LivingEntity living, @NotNull ItemStack stack, int count) {
		if (world.isClientSide || count == getUseDuration(stack, living) || count % 5 != 0) {
			return;
		}

		int sheared = 0;
		AABB area = new AABB(living.position(), living.position()).inflate(range);
		for (Entity entity : world.getEntitiesOfClass(Entity.class, area, Shearable.class::isInstance)) {
			if (sheared >= perPulse || stack.isEmpty()) {
				break;
			}
			Shearable shearable = (Shearable) entity;
			if (shearable.readyForShearing()) {
				shearable.shear(living.getSoundSource());
				stack.hurtAndBreak(1, living, LivingEntity.getSlotForHand(living.getUsedItemHand()));
				sheared++;
			}
		}
	}

	@Override
	public boolean isValidRepairItem(ItemStack toRepair, @NotNull ItemStack repairBy) {
		return repairBy.is(BotaniaItems.terrasteel) || super.isValidRepairItem(toRepair, repairBy);
	}
}
