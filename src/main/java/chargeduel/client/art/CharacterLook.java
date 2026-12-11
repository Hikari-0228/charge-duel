package chargeduel.client.art;

import chargeduel.battle.CharacterFactory;

import java.awt.Color;

/** 每個角色的配色（佔位圖和畫面點綴用）。 */
public final class CharacterLook {

    public final Color hair;
    public final Color hairDark;
    public final Color outfit;
    public final Color outfitDark;
    public final Color weapon;
    public final Color weaponDark;

    private CharacterLook(Color hair, Color hairDark, Color outfit, Color outfitDark,
                          Color weapon, Color weaponDark) {
        this.hair = hair;
        this.hairDark = hairDark;
        this.outfit = outfit;
        this.outfitDark = outfitDark;
        this.weapon = weapon;
        this.weaponDark = weaponDark;
    }

    private static final CharacterLook HIZUKI = new CharacterLook(
            new Color(224, 72, 60), new Color(168, 44, 48),
            new Color(60, 50, 70), new Color(35, 30, 45),
            new Color(200, 210, 225), new Color(120, 130, 150));
    private static final CharacterLook YUKIRIN = new CharacterLook(
            new Color(143, 184, 232), new Color(90, 127, 184),
            new Color(215, 225, 240), new Color(140, 155, 185),
            new Color(70, 110, 170), new Color(40, 65, 110));
    private static final CharacterLook WAKABA = new CharacterLook(
            new Color(108, 196, 106), new Color(62, 138, 72),
            new Color(245, 240, 225), new Color(190, 180, 160),
            new Color(150, 105, 60), new Color(100, 70, 40));

    public static CharacterLook of(String characterId) {
        if (CharacterFactory.YUKIRIN.equals(characterId)) {
            return YUKIRIN;
        } else if (CharacterFactory.WAKABA.equals(characterId)) {
            return WAKABA;
        }
        return HIZUKI;
    }

    /** 代表色（選角格子邊框、HP 條名稱等）。 */
    public static Color mainColor(String characterId) {
        return of(characterId).hair;
    }
}
