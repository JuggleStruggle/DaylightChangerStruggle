package jugglestruggle.timechangerstruggle.mixin.client.widget;

import java.util.function.Function;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.text.MutableText;

/**
 * @author JuggleStruggle
 * @implNote Created on 03-Feb-2022, Thursday
 */
@Mixin(CyclingButtonWidget.Builder.class)
public interface CyclingButtonWidgetBuilderAccessor<T>
{
	@Accessor("labelType")
	CyclingButtonWidget.LabelType getDisplayState();

	@Accessor("narrationMessageFactory")
	Function<CyclingButtonWidget<T>, MutableText> getNarrationMessageFactory();
}
