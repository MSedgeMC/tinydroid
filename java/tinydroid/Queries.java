// Parts follow Android (Apache-2.0), see NOTICE
package tinydroid;

import android.content.res.AssetManager;
import android.content.res.XmlResourceParser;
import android.util.ArraySet;
import java.io.IOException;
import org.xmlpull.v1.XmlPullParser;

/** Out of the manifest of an APK: what a <queries> element of Android 11 says. For now, the packages that it names; the intents and providers in one are not looked at yet. */
final class Queries {
    static final String ANDROID = "http://schemas.android.com/apk/res/android";

/** The packages that the BASE manifest of an APK names in <queries>. An APK without one names none; this is read by the same parser that reads everything else in an APK.
 *  A folder of split APKs is read at its base alone (Bundles.base): the manifest of a split is not looked at, and neither are the intents and providers of <queries>. */
    static ArraySet<String> read(String apk) {
        ArraySet<String> l = new ArraySet<>();
        if (apk == null) return l;
        AssetManager a = new AssetManager();
        try {
            if (a.addAssetPath(apk) != 0) {
            XmlResourceParser p = a.openXmlResourceParser("AndroidManifest.xml");
            try {
                boolean in = false;
                for (int k = p.getEventType(); k != XmlPullParser.END_DOCUMENT; k = p.next()) {
                    if (k == XmlPullParser.START_TAG) {
                        String n = p.getName();
                        if (n.equals("queries")) in = true;
                        else if (in && n.equals("package")) { String m = p.getAttributeValue(ANDROID, "name"); if (m != null && !m.isEmpty()) l.add(m); }
                    } else if (k == XmlPullParser.END_TAG && "queries".equals(p.getName())) in = false;
                }
            } finally { p.close(); }
            }
        } catch (org.xmlpull.v1.XmlPullParserException | IOException e) { android.util.Log.w("tinydroid", "queries " + apk, e); }
        finally { a.close(); }
        return l;
    }
}
