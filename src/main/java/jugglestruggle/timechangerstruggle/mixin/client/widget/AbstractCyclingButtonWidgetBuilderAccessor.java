package jugglestruggle.timechangerstruggle.mixin.client.widget;

import java.util.function.Function;
import java.util.function.Supplier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.gui.widget.AbstractCyclingButtonWidget;
import net.minecraft.client.gui.widget.AbstractCyclingButtonWidget.Values;
import net.minecraft.text.Text;

/**
 * Split from Cycling Button's Accessor due to 26.4 creating an abstract 
 * variant of the Cycling Button which has most of the core elements needed
 * for it to function.
 * 
 * @author JuggleStruggle
 * @implNote v0.0.5+26.4 
 */
@Mixin(AbstractCyclingButtonWidget.Builder.class)
public interface AbstractCyclingButtonWidgetBuilderAccessor<T>
{
	@Accessor("values")
	Values<T> getValues();
	
	@Accessor("valueSupplier")
	Supplier<T> getValueSupplier();

	@Accessor("valueToText")
	Function<T, Text> getValueToText();
}
