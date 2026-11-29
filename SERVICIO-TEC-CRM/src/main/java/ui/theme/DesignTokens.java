package ui.theme;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.border.Border;

/**
 * Arquitectura de Design Tokens en 3 capas (Primitive -> Semantic -> Component)
 * basada en los lineamientos de Design System y UI/UX Pro Max.
 */
public final class DesignTokens {

    private DesignTokens() {}

    // =========================================================================
    // CAPA 1: PRIMITIVE TOKENS (Valores base sin significado semántico)
    // =========================================================================
    public static final Color BLUE_50  = new Color(0xEFF6FF);
    public static final Color BLUE_100 = new Color(0xDBEAFE);
    public static final Color BLUE_200 = new Color(0xBFDBFE);
    public static final Color BLUE_500 = new Color(0x3B82F6);
    public static final Color BLUE_700 = new Color(0x1D4ED8);
    public static final Color BLUE_800 = new Color(0x1E40AF);
    public static final Color BLUE_900 = new Color(0x1E3A8A);

    public static final Color ORANGE_600 = new Color(0xEA580C);
    public static final Color ORANGE_700 = new Color(0xC2410C);

    public static final Color SLATE_50  = new Color(0xF8FAFC);
    public static final Color SLATE_100 = new Color(0xF1F5F9);
    public static final Color SLATE_200 = new Color(0xE2E8F0);
    public static final Color SLATE_300 = new Color(0xCBD5E1);
    public static final Color SLATE_400 = new Color(0x94A3B8);
    public static final Color SLATE_500 = new Color(0x64748B);
    public static final Color SLATE_600 = new Color(0x475569);
    public static final Color SLATE_700 = new Color(0x334155);
    public static final Color SLATE_800 = new Color(0x1E293B);
    public static final Color SLATE_900 = new Color(0x0F172A);

    public static final Color GREEN_50  = new Color(0xDCFCE7);
    public static final Color GREEN_300 = new Color(0x86EFAC);
    public static final Color GREEN_800 = new Color(0x166534);

    public static final Color AMBER_50  = new Color(0xFEF3C7);
    public static final Color AMBER_300 = new Color(0xFCD34D);
    public static final Color AMBER_800 = new Color(0x92400E);

    public static final Color RED_50  = new Color(0xFEE2E2);
    public static final Color RED_300 = new Color(0xFCA5A5);
    public static final Color RED_600 = new Color(0xDC2626);
    public static final Color RED_800 = new Color(0x991B1B);

    public static final Color WHITE = Color.WHITE;

    // Escala de espaciado (base 4px)
    public static final int SPACE_4  = 4;
    public static final int SPACE_8  = 8;
    public static final int SPACE_12 = 12;
    public static final int SPACE_16 = 16;
    public static final int SPACE_20 = 20;
    public static final int SPACE_24 = 24;
    public static final int SPACE_32 = 32;

    // Radios consistentes
    public static final int RADIUS_SM = 6;
    public static final int RADIUS_MD = 10;
    public static final int RADIUS_LG = 12;

    // =========================================================================
    // CAPA 2: SEMANTIC TOKENS (Propósito y contraste >= 4.5:1)
    // =========================================================================
    public static final Color COLOR_BG_APP         = SLATE_100;
    public static final Color COLOR_BG_SIDEBAR     = SLATE_900;
    public static final Color COLOR_SIDEBAR_HOVER  = SLATE_800;
    public static final Color COLOR_SIDEBAR_ACTIVE = BLUE_800;
    public static final Color COLOR_SURFACE        = WHITE;
    public static final Color COLOR_SURFACE_SUBTLE = SLATE_50;
    public static final Color COLOR_MUTED          = BLUE_50;

    public static final Color COLOR_PRIMARY        = BLUE_800;
    public static final Color COLOR_PRIMARY_HOVER  = BLUE_700;
    public static final Color COLOR_PRIMARY_LIGHT  = BLUE_100;
    public static final Color COLOR_ACCENT         = ORANGE_600;
    public static final Color COLOR_ACCENT_HOVER   = ORANGE_700;

    public static final Color COLOR_TEXT_PRIMARY   = SLATE_900;
    public static final Color COLOR_TEXT_SECONDARY = SLATE_600;
    public static final Color COLOR_TEXT_MUTED     = SLATE_500;
    public static final Color COLOR_TEXT_ON_DARK   = SLATE_50;
    public static final Color COLOR_TEXT_SIDEBAR   = SLATE_300;
    public static final Color COLOR_TEXT_ON_PRIMARY = WHITE;

    public static final Color COLOR_BORDER         = SLATE_200;
    public static final Color COLOR_BORDER_INPUT   = SLATE_300;
    public static final Color COLOR_BORDER_FOCUS   = BLUE_800;

    // Semánticos de estado
    public static final Color SUCCESS_BG     = GREEN_50;
    public static final Color SUCCESS_FG     = GREEN_800;
    public static final Color SUCCESS_BORDER = GREEN_300;

    public static final Color WARNING_BG     = AMBER_50;
    public static final Color WARNING_FG     = AMBER_800;
    public static final Color WARNING_BORDER = AMBER_300;

    public static final Color DANGER_BG     = RED_50;
    public static final Color DANGER_FG     = RED_800;
    public static final Color DANGER_BORDER = RED_300;
    public static final Color DANGER_SOLID  = RED_600;

    public static final Color INFO_BG     = BLUE_100;
    public static final Color INFO_FG     = BLUE_900;
    public static final Color INFO_BORDER = BLUE_200;

    // =========================================================================
    // CAPA 3: COMPONENT TOKENS (Tipografía y medidas de componentes)
    // =========================================================================
    private static final String SANS_FAMILY = "Segoe UI";
    private static final String MONO_FAMILY = "Consolas";

    public static final Font FONT_H1       = new Font(SANS_FAMILY, Font.BOLD, 22);
    public static final Font FONT_H2       = new Font(SANS_FAMILY, Font.BOLD, 16);
    public static final Font FONT_H3       = new Font(SANS_FAMILY, Font.BOLD, 14);
    public static final Font FONT_BODY     = new Font(SANS_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(SANS_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL    = new Font(SANS_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_BADGE    = new Font(SANS_FAMILY, Font.BOLD, 11);
    public static final Font FONT_KPI      = new Font(SANS_FAMILY, Font.BOLD, 24);
    public static final Font FONT_MONO     = new Font(MONO_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_MONO_BOLD = new Font(MONO_FAMILY, Font.BOLD, 13);

    public static final int SIDEBAR_WIDTH  = 244;
    public static final int TOPBAR_HEIGHT  = 64;
    public static final int BUTTON_HEIGHT  = 38;
    public static final int INPUT_HEIGHT   = 38;
    public static final int TABLE_ROW_HEIGHT = 42;

    public static Border emptyPadding(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    public static Border emptyPadding(int all) {
        return BorderFactory.createEmptyBorder(all, all, all, all);
    }
}
