package sentinel.general;

import java.io.File;

public class TestLogoPath {
    public static void main(String[] args) {
        File f = new File("src/sentinel/general/resources/Sentinel_logo.png");
        System.out.println("Logo exists: " + f.exists());
        System.out.println("Absolute path: " + f.getAbsolutePath());
    }
}
