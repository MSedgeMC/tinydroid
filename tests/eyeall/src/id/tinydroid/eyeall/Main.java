package id.tinydroid.eyeall;

import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;

/** Asks for QUERY_ALL_PACKAGES, and so sees all, and says so in its log (tests/visibility.sh). */
public class Main extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        PackageManager pm = getPackageManager();
        StringBuilder l = new StringBuilder("all=" + pm.getInstalledPackages(0).size());
        try { pm.getPackageInfo("id.tinydroid.hidden", 0); l.append(" hidden=true"); } catch (PackageManager.NameNotFoundException e) { l.append(" hidden=false"); }
        Log.i("Eye", l.toString());
        finish();
    }
}
