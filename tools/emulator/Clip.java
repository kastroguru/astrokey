import android.content.ClipData;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Puts a text file on the clipboard of an emulator with `adb root`; `adb shell input text` is slow and knows only ASCII.
 *
 *     javac -source 8 -target 8 -cp $SDK/platforms/android-36/android.jar -d . Clip.java
 *     $SDK/build-tools/35.0.0/d8 --min-api 26 --output clip.jar Clip.class
 *     adb push clip.jar text.txt /data/local/tmp/
 *     adb shell "su shell sh -c 'CLASSPATH=/data/local/tmp/clip.jar app_process / Clip /data/local/tmp/text.txt'"
 *     adb shell input keyevent 279      # paste into the field that has the focus
 */
public class Clip {
    public static void main(String[] args) throws Exception {
        String text = new String(Files.readAllBytes(Paths.get(args[0])), "UTF-8").trim();
        Object binder = Class.forName("android.os.ServiceManager").getMethod("getService", String.class).invoke(null, "clipboard");
        Object service = Class.forName("android.content.IClipboard$Stub")
            .getMethod("asInterface", Class.forName("android.os.IBinder")).invoke(null, binder);
        for (Method method : service.getClass().getMethods()) {
            if (!method.getName().equals("setPrimaryClip")) continue;
            Class<?>[] types = method.getParameterTypes();
            Object[] values = new Object[types.length];
            boolean named = false;
            for (int i = 0; i < types.length; i++) {
                if (types[i] == ClipData.class) values[i] = ClipData.newPlainText("test", text);
                else if (types[i] != String.class) values[i] = 0;
                else if (!named) { values[i] = "com.android.shell"; named = true; }
            }
            method.invoke(service, values);
            System.out.println("clipboard: " + text.length() + " characters");
            return;
        }
    }
}
