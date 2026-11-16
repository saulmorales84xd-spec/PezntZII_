package net.saullmc.pezntz.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Inventory;
import net.saullmc.pezntz.PezntZMod;
import net.saullmc.pezntz.menu.CadaverMenu;
import net.saullmc.pezntz.network.NetworkHandler;
import net.saullmc.pezntz.network.RecuperarCadaverPacket;

public class CadaverScreen extends AbstractContainerScreen<CadaverMenu> {

    private static final ResourceLocation TEXTURA =
            new ResourceLocation("minecraft", "textures/gui/container/generic_54.png");

    public static final boolean MOSTRAR_BOTON = true;

    public static final ResourceLocation TEXTURA_BOTON =
            new ResourceLocation(PezntZMod.MOD_ID, "textures/gui/boton.png");

    public static final int BOTON_ANCHO = 32;
    public static final int BOTON_ALTO = 16;

    public static final float BOTON_ESCALA = 1.3F;

    public static final int BOTON_OFFSET_X = 0;
    public static final int BOTON_OFFSET_Y = 4;

    public static final boolean BOTON_PEGADO_ABAJO = true;

    public static final boolean BOTON_TEXTO = true;

    /** Texto en el centro del boton. */
    public static final String BOTON_TECLA = "CLICK";

    /** Texto a un lado del boton. */
    public static final String BOTON_ACCION = "Transferir Items";

    public static final int BOTON_COLOR_TEXTO = 0xFFFFFFFF;

    public static final boolean BOTON_SOMBRA_TEXTO = false;

    /** Tamano de la tecla dentro del boton (1.0 = tamano normal de la letra, crece con BOTON_ESCALA). */
    public static final float BOTON_TECLA_ESCALA = 0.75F;
    public static final float BOTON_TECLA_OFFSET_X = 0.0F;
    public static final float BOTON_TECLA_OFFSET_Y = 0.0F;

    /** true = la accion sale a la derecha del boton; false = a la izquierda. */
    public static final boolean ACCION_A_LA_DERECHA = true;
    public static final float ACCION_ESCALA = 1.0F;
    /** Separacion entre el boton y la accion (pixeles). */
    public static final int ACCION_HUECO = 4;
    public static final float ACCION_OFFSET_X = 0.0F;
    public static final float ACCION_OFFSET_Y = 0.0F;
    public static final int ACCION_COLOR = 0xFFFFFFFF;
    public static final boolean ACCION_SOMBRA = false;

    /** true = el boton y su accion juntos quedan centrados debajo del cofre. */
    public static final boolean CENTRAR_CON_ACCION = true;

    public static final float BOTON_TINTE_ENCIMA = 1.25F;

    public static final boolean BOTON_TOOLTIP = true;

    public static final String BOTON_TOOLTIP_TEXTO = "Transladar Items";

    public static final String BOTON_SONIDO = "minecraft:ui.button.click";

    private final int filas;

    private int botonX;
    private int botonY;
    private int botonAnchoFinal;
    private int botonAltoFinal;

    public CadaverScreen(CadaverMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);

        this.filas = menu.getFilas();
        this.imageWidth = CadaverMenu.ANCHO_GUI;
        this.imageHeight = menu.getAltoGui();
        this.inventoryLabelY = this.imageHeight - 94;

        this.botonAnchoFinal = Math.max(1, Math.round(BOTON_ANCHO * BOTON_ESCALA));
        this.botonAltoFinal = Math.max(1, Math.round(BOTON_ALTO * BOTON_ESCALA));
    }

    private boolean hayBoton() {
        return MOSTRAR_BOTON && this.menu.esDuenio();
    }

    @Override
    protected void init() {
        super.init();

        this.botonAnchoFinal = Math.max(1, Math.round(BOTON_ANCHO * BOTON_ESCALA));
        this.botonAltoFinal = Math.max(1, Math.round(BOTON_ALTO * BOTON_ESCALA));

        int corrimiento = 0;
        if (CENTRAR_CON_ACCION && BOTON_TEXTO && !BOTON_ACCION.isEmpty()) {
            int anchoAccion = Math.round(this.font.width(BOTON_ACCION) * ACCION_ESCALA) + ACCION_HUECO;
            corrimiento = (ACCION_A_LA_DERECHA ? -anchoAccion : anchoAccion) / 2;
        }

        this.botonX = this.leftPos + (this.imageWidth - this.botonAnchoFinal) / 2 + BOTON_OFFSET_X + corrimiento;

        this.botonY = BOTON_PEGADO_ABAJO
                ? this.topPos + this.imageHeight + BOTON_OFFSET_Y
                : this.topPos + BOTON_OFFSET_Y;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        if (hayBoton()) {
            dibujarBoton(guiGraphics, mouseX, mouseY);
        }

        this.renderTooltip(guiGraphics, mouseX, mouseY);

        if (hayBoton() && BOTON_TOOLTIP && encimaDelBoton(mouseX, mouseY)) {
            guiGraphics.renderTooltip(this.font,
                    Component.literal(BOTON_TOOLTIP_TEXTO), mouseX, mouseY);
        }
    }

    private void dibujarBoton(GuiGraphics g, int mouseX, int mouseY) {
        boolean encima = encimaDelBoton(mouseX, mouseY);
        float tinte = encima ? BOTON_TINTE_ENCIMA : 1.0F;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(tinte, tinte, tinte, 1.0F);

        g.blit(TEXTURA_BOTON,
                this.botonX, this.botonY,
                this.botonAnchoFinal, this.botonAltoFinal,
                0.0F, 0.0F,
                BOTON_ANCHO, BOTON_ALTO,
                BOTON_ANCHO, BOTON_ALTO);

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();

        if (!BOTON_TEXTO) return;

        float centroY = this.botonY + this.botonAltoFinal / 2.0F;

        textoCentrado(g, BOTON_TECLA,
                this.botonX + this.botonAnchoFinal / 2.0F + BOTON_TECLA_OFFSET_X,
                centroY + BOTON_TECLA_OFFSET_Y,
                BOTON_ESCALA * BOTON_TECLA_ESCALA, BOTON_COLOR_TEXTO, BOTON_SOMBRA_TEXTO);

        if (BOTON_ACCION.isEmpty()) return;

        float anchoAccion = this.font.width(BOTON_ACCION) * ACCION_ESCALA;
        float accionX = ACCION_A_LA_DERECHA
                ? this.botonX + this.botonAnchoFinal + ACCION_HUECO
                : this.botonX - ACCION_HUECO - anchoAccion;

        textoCentrado(g, BOTON_ACCION, accionX + anchoAccion / 2.0F + ACCION_OFFSET_X, centroY + ACCION_OFFSET_Y,
                ACCION_ESCALA, ACCION_COLOR, ACCION_SOMBRA);
    }

    /** Dibuja un texto con su centro en (centroX, centroY). */
    private void textoCentrado(GuiGraphics g, String texto, float centroX, float centroY,
                               float escala, int color, boolean sombra) {
        if (texto.isEmpty() || escala <= 0.0F) return;

        float ancho = this.font.width(texto) * escala;
        float alto = (this.font.lineHeight - 2) * escala;

        g.pose().pushPose();
        g.pose().translate(centroX - ancho / 2.0F, centroY - alto / 2.0F, 0.0F);
        g.pose().scale(escala, escala, 1.0F);
        g.drawString(this.font, texto, 0, 0, color, sombra);
        g.pose().popPose();
    }

    private boolean encimaDelBoton(double mouseX, double mouseY) {
        return mouseX >= this.botonX && mouseX < this.botonX + this.botonAnchoFinal
                && mouseY >= this.botonY && mouseY < this.botonY + this.botonAltoFinal;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int boton) {
        if (boton == 0 && hayBoton() && encimaDelBoton(mouseX, mouseY)) {
            NetworkHandler.sendToServer(new RecuperarCadaverPacket(this.menu.getPos()));
            sonar();
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, boton);
    }

    private static void sonar() {
        SoundEvent evento = BuiltInRegistries.SOUND_EVENT.get(new ResourceLocation(BOTON_SONIDO));
        if (evento == null) return;

        Minecraft.getInstance().getSoundManager().play(
                net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(evento, 1.0F));
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        guiGraphics.blit(TEXTURA, x, y, 0, 0, this.imageWidth, this.filas * 18 + 17);
        guiGraphics.blit(TEXTURA, x, y + this.filas * 18 + 17, 0, 126, this.imageWidth, 96);
    }
}
