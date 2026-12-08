package jugglestruggle.timechangerstruggle.client.config.widget;

import jugglestruggle.timechangerstruggle.client.widget.CyclingButtonWidgetEx;
import jugglestruggle.timechangerstruggle.client.widget.SelfWidgetRender;
import jugglestruggle.timechangerstruggle.client.widget.SelfWidgetRendererInheritor;
import jugglestruggle.timechangerstruggle.config.property.BaseProperty;
import jugglestruggle.timechangerstruggle.config.property.BooleanValue;
import jugglestruggle.timechangerstruggle.config.property.EnumValue;
import jugglestruggle.timechangerstruggle.mixin.client.widget.AbstractCyclingButtonWidgetBuilderAccessor;
import jugglestruggle.timechangerstruggle.mixin.client.widget.CyclingButtonWidgetBuilderAccessor;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.AbstractCyclingButtonWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.text.MutableText;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import com.google.common.collect.ImmutableList;

/**
 * @author JuggleStruggle
 * @implNote Created on 30-Jan-2022, Sunday
 */
public class CyclingWidgetConfig<B extends BaseProperty<B, T>, T> extends CyclingButtonWidget<T> 
implements WidgetConfigInterface<B, T>, SelfWidgetRendererInheritor<CyclingWidgetConfig<B, T>>
{
	private final B property;
	private final SelfWidgetRender<CyclingWidgetConfig<B, T>> renderer;
	private final CyclingButtonWidgetEx.TooltipFactoryEx<T> tooltipFactoryEx;
	
	private T initial;
	private List<OrderedText> cachedTooltipText;
	
	/**
	 * This cycling widget config will provide its own callback as to avoid using mixins again,
	 * but that callback will also call this callback :)
	 */
	private final UpdateCallback<T> externalCallback;
	
	protected CyclingWidgetConfig(B property, int width, int height, Text optionText, 
		int index, T value, Supplier<T> valueSupplier, Values<T> values, Function<T, Text> valueToText,
		Function<CyclingButtonWidget<T>, MutableText> narrationFactory, UpdateCallback<T> externalCallback, 
		CyclingButtonWidgetEx.TooltipFactoryEx<T> tooltipFactory, CyclingButtonWidget.LabelType displayState)
	{
		super(0, 0, width, height, optionText, index, value, valueSupplier, values, valueToText, 
			narrationFactory, new SetPropertyValueCallback<B, T>(), null, displayState, null);
		
		this.property = property;
		this.initial = property.get();
		
		this.externalCallback = externalCallback;
		this.renderer = new SelfWidgetRender<>(this, null);
		this.tooltipFactoryEx = tooltipFactory;
		
		this.refreshTooltip();
	}

	@Override
	protected void refreshTooltip()
	{
		// See CyclingButtonWidgetEx's comment for this method.
		if (this.tooltipFactoryEx != null)
			this.cachedTooltipText = this.tooltipFactoryEx.apply(this.getValue());
	}
	
	@Override
	public List<OrderedText> getOrderedTooltip() {
		return this.cachedTooltipText;
	}

	@Override
	public SelfWidgetRender<CyclingWidgetConfig<B, T>> getWidgetRenderer() {
		return this.renderer;
	}
	@Override
	public void drawIcon(DrawContext ctx) {
		this.renderer.renderButton(ctx, ctx.getMouseX(), ctx.getMouseY(), ctx.getDynamicDeltaTicks());
	}
	
	@Override
	public boolean isValid() {
		return true;
	}

	@Override
	public B getProperty() {
		return this.property;
	}
	@Override
	public T getInitialValue() {
		return this.initial;
	}
	@Override
	public void setInitialValue(T value) {
		this.initial = value;
	}
	@Override
	public boolean isDefaultValue() {
		return false;
	}
	@Override
	public void setValue(T value)
	{
		super.setValue(value);
		this.onValueChanged(value);
	}
	private void onValueChanged(T newValue)
	{
		this.property.set(newValue);
		
		if (this.externalCallback != null)
			this.externalCallback.onValueChange(this, newValue);
	}
	@Override
	public void forceSetWidgetValueToDefault(boolean justInitial) {
		this.setPropertyValueToDefault(justInitial);
	}
	@Override
	public void setPropertyValueToDefault(boolean justInitial)
	{
		if (justInitial)
		{
			if (this.initial != null)
				this.setValue(this.initial);
		}
		else
		{
			final T defaultValue = this.property.getDefaultValue();
			
			if (defaultValue != null)
				this.setValue(defaultValue);
		}
	}
	
	
	public static WidgetConfigBuilderBoolean booleanCycle(BooleanValue property, Text trueText, Text falseText)
	{
		Function<Boolean, Text> valueToText;
		
		final boolean trueTextIsNull = trueText == null;
		final boolean falseTextIsNull = falseText == null;
		
		if (trueTextIsNull && falseTextIsNull)
			valueToText = state -> Text.empty();
		else if (trueTextIsNull)
			valueToText = state -> falseText;
		else if (falseTextIsNull)
			valueToText = state -> trueText;
		else
			valueToText = state -> state ? trueText : falseText;
		
		WidgetConfigBuilderBoolean wcbb = new WidgetConfigBuilderBoolean(
			property, valueToText
		);
		
		wcbb.values(ImmutableList.of(true, false));
		
		return wcbb;
	}
	public static <EV extends Enum<EV>> WidgetConfigBuilderEnum<EV> enumCycle(EnumValue<EV> property)
	{
		Function<EV, Text> valueToText = property.getVTT();
		
		if (valueToText == null)
			valueToText = value -> Text.of(value.toString());
		
		WidgetConfigBuilderEnum<EV> wcbe = new WidgetConfigBuilderEnum<>(property, valueToText);
		wcbe.values(property.getEnumValues());
		
		return wcbe;
	}
	

	protected static class SetPropertyValueCallback<B extends BaseProperty<B, T>, T> implements UpdateCallback<T>
	{
		protected SetPropertyValueCallback() { }
		
		@Override @SuppressWarnings("unchecked")
		public void onValueChange(AbstractCyclingButtonWidget<T> button, T value) {
			((CyclingWidgetConfig<B, T>)button).onValueChanged(value);
		}
	}
	public static class WidgetConfigBuilder<B extends BaseProperty<B, V>, V> extends CyclingButtonWidgetEx.WidgetBuilderAbstract<V>
	{
		public final B propertyRepresented;
		
		public WidgetConfigBuilder(B property, Function<V, Text> valueToText) {
			super(valueToText, property.get()); this.propertyRepresented = property;
		}
		
		public CyclingWidgetConfig<B, V> build(int width, int height, Text optionText) {
			return this.build(width, height, optionText, (b, v) -> {});
		}
		@SuppressWarnings("unchecked")
		public CyclingWidgetConfig<B, V> build(int width, int height, Text optionText, UpdateCallback<V> callback)
		{
			final CyclingButtonWidgetBuilderAccessor<V> cAccessor = (CyclingButtonWidgetBuilderAccessor<V>)this;
			final AbstractCyclingButtonWidgetBuilderAccessor<V> aAccessor = (AbstractCyclingButtonWidgetBuilderAccessor<V>)this;
			
			List<V> defaults = aAccessor.getValues().getDefaults();
			V startingValue = aAccessor.getValueSupplier().get();
			
			return new CyclingWidgetConfig<>(this.propertyRepresented, width, height, optionText, 
				defaults.indexOf(startingValue), startingValue, aAccessor.getValueSupplier(), 
				aAccessor.getValues(), aAccessor.getValueToText(), cAccessor.getNarrationMessageFactory(), 
				callback, this.tooltipFactoryEx, cAccessor.getDisplayState());
		}
	}
	public static class WidgetConfigBuilderBoolean extends WidgetConfigBuilder<BooleanValue, Boolean>
	{
		public WidgetConfigBuilderBoolean(BooleanValue property, Function<Boolean, Text> valueToText) {
			super(property, valueToText);
		}
	}
	public static class WidgetConfigBuilderEnum<EV extends Enum<EV>> extends WidgetConfigBuilder<EnumValue<EV>, EV>
	{
		public WidgetConfigBuilderEnum(EnumValue<EV> property, Function<EV, Text> valueToText) {
			super(property, valueToText);
		}
	}
}

