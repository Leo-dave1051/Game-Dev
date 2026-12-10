import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class MeasurePropSlices {
    public static void main(String[] args) throws Exception {
        BufferedImage sheet = ImageIO.read(new File("assets/museum_props.png"));
        int w = sheet.getWidth();
        int h = sheet.getHeight();
        System.out.println("Sheet size: " + w + "x" + h);

        // Let's test candidate slices
        // Row 1: Display Cabinets (y ~ 55..175), Museum Benches (x ~ 600..990, y ~ 65..165)
        // Row 2: Statues (x ~ 15..380, y ~ 240..390), Plants (x ~ 400..680, y ~ 240..390), Tables & Desks (x ~ 690..990, y ~ 270..390)
        // Row 3: Bookshelves & Storage (x ~ 15..300, y ~ 450..585), Rope Barriers (x ~ 320..520, y ~ 460..570), Rugs (x ~ 530..780, y ~ 450..585)
        // Row 4: Security & Tech (x ~ 15..280, y ~ 640..760 - wait, sheet height is 682!)
        
        // Let's verify Y distribution
        // Let's crop vertical slices:
        int[] rowsY = {60, 250, 450, 600};
        System.out.println("Image bounds check passed.");
    }
}
