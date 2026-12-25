package aedan.glow;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class GlowFeature<T extends LivingEntity, M extends BipedEntityModel<T>> extends FeatureRenderer<T, M> {
    private static final int FRAMES = 24;
    private final BipedEntityModel<T> inner;
    private final BipedEntityModel<T> outer;

    public GlowFeature(FeatureRendererContext<T, M> context, BipedEntityModel<T> inner, BipedEntityModel<T> outer) {
        super(context);
        this.inner = inner;
        this.outer = outer;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider providers, int light, T entity,
                       float limbAngle, float limbDistance, float tickDelta, float animationProgress,
                       float headYaw, float headPitch) {
        int frame = (int) (animationProgress / 2.0F) % FRAMES;
        for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = entity.getEquippedStack(slot);
            if (!(stack.getItem() instanceof ArmorItem) || !stack.hasGlint()) continue;

            boolean legs = slot == EquipmentSlot.LEGS;
            BipedEntityModel<T> model = legs ? inner : outer;
            getContextModel().setAttributes(model);
            model.setVisible(false);
            model.head.visible = model.hat.visible = slot == EquipmentSlot.HEAD;
            model.body.visible = slot == EquipmentSlot.CHEST || legs;
            model.rightArm.visible = model.leftArm.visible = slot == EquipmentSlot.CHEST;
            model.rightLeg.visible = model.leftLeg.visible = legs || slot == EquipmentSlot.FEET;

            Identifier texture = new Identifier("aedanglow",
                    String.format("textures/armor/%s_%02d.png", legs ? "inner" : "outer", frame));
            // "Eyes" layer: adds light and ignores darkness
            VertexConsumer buffer = providers.getBuffer(RenderLayer.getEyes(texture));
            model.render(matrices, buffer, 0xF000F0, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
