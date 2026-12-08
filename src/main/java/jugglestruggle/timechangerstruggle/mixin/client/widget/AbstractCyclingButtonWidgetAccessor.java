package jugglestruggle.timechangerstruggle.mixin.client.widget;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.client.gui.widget.AbstractCyclingButtonWidget;

/**
 * v0.0.5+26.4 change: Abstract Cycling Button now contains the required 
 * fields instead of the Cycling Button, so this class was renamed to 
 * better reflect as such, splits incompatible elements, alongside removing
 * certain accessor methods that are now protected instead of private.
 * 
 * @author JuggleStruggle
 * @implNote Introduced in v0.0.2, Renamed in v0.0.5+26.4
 */
@Mixin(AbstractCyclingButtonWidget.class)
public interface AbstractCyclingButtonWidgetAccessor<T>
{
	// Introduced in v0.0.5
	@Invoker(value = "cycle")
	void dcs_cycle(int amount); 
}
