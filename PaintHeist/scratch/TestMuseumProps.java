import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class TestMuseumProps {
    public static void main(String[] args) throws Exception {
        System.out.println("Testing MuseumProps Sprite Extractor...");
        
        MuseumProps.loadAssets();
        
        MuseumProps.PropType[] requiredProps = {
            MuseumProps.PropType.CABINET_VASE,
            MuseumProps.PropType.CABINET_CROWN,
            MuseumProps.PropType.STATUE_MARBLE,
            MuseumProps.PropType.STATUE_LION,
            MuseumProps.PropType.BENCH_RED,
            MuseumProps.PropType.TABLE_DESK,
            MuseumProps.PropType.WARDROBE_OAK,
            MuseumProps.PropType.PLANT_FICUS,
            MuseumProps.PropType.PLANT_URN,
            MuseumProps.PropType.ROPE_BARRIER,
            MuseumProps.PropType.RUG_RED,
            MuseumProps.PropType.RUG_BLUE,
            MuseumProps.PropType.SECURITY_PANEL,
            MuseumProps.PropType.CAMERA_WALL
        };
        
        for (MuseumProps.PropType prop : requiredProps) {
            BufferedImage sprite = MuseumProps.getSprite(prop);
            if (sprite == null) {
                throw new AssertionError("Prop sprite is null for: " + prop);
            }
            if (sprite.getWidth() <= 0 || sprite.getHeight() <= 0) {
                throw new AssertionError("Invalid sprite size for: " + prop + " (" + sprite.getWidth() + "x" + sprite.getHeight() + ")");
            }
            System.out.println("  [PASS] Prop " + prop + ": " + sprite.getWidth() + "x" + sprite.getHeight());
        }
        
        System.out.println(">>> ALL 14 PROPS EXTRACTED SUCCESSFULLY! <<<");
    }
}
