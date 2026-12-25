import com.google.zxing.*;
import com.google.zxing.common.BitMatrix;
import java.io.File;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.Map;

// Local offline fixtures only. Run with ZXing core on the classpath.
class QrFixtures {
    public static void main(String[] args) throws Exception {
        var payments = java.nio.file.Files.readAllLines(
            java.nio.file.Path.of("app/src/test/resources/evaluation/vietqr.tsv"));
        for (var entry : Map.of("payment",payments.get(1).split("\t")[1],
                "payment-open",payments.get(0).split("\t")[1],
                "payment-invalid",payments.get(5).split("\t")[1],
                "wifi","WIFI:T:nopass;S:ScamShield-Lab;;",
                "smsto","SMSTO:000:DEMO", "idn","https://tài-liệu.example/",
                "blocked","https://shoppe.example/login",
                "plain","Mẫu dùng thử, không có giao dịch").entrySet()) {
            BitMatrix bits = new MultiFormatWriter().encode(entry.getValue(), BarcodeFormat.QR_CODE,
                768,768,Map.of(EncodeHintType.CHARACTER_SET,"UTF-8"));
            var image = new BufferedImage(768,768,BufferedImage.TYPE_BYTE_BINARY);
            for (int x=0;x<768;x++) for (int y=0;y<768;y++) image.setRGB(x,y,bits.get(x,y)?0:0xffffff);
            ImageIO.write(image,"png",new File("test-fixtures/qr-"+entry.getKey()+".png"));
        }
    }
}
