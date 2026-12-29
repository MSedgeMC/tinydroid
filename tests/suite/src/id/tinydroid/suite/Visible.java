
package id.tinydroid.suite;

import android.content.pm.PackageInstaller;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;

import static id.tinydroid.suite.Suite.eq;

final class Visible {
    static void all(Suite s) {
        PackageManager pm = s.getPackageManager();
        s.test("packages that the manifest names", () -> {
            try { eq(pm.getPackageInfo("id.tinydroid.queries", 0).packageName, "id.tinydroid.queries"); } catch (Exception e) { throw new AssertionError("the named package is kept hidden", e); }
            try { eq(pm.getApplicationInfo("id.tinydroid.queries", 0).packageName, "id.tinydroid.queries"); } catch (Exception e) { throw new AssertionError("the named application is kept hidden", e); }
            eq(pm.getLaunchIntentForPackage("id.tinydroid.queries") != null, true);
            java.util.Set<String> l = new java.util.HashSet<>();
            for (android.content.pm.PackageInfo p : pm.getInstalledPackages(0)) l.add(p.packageName);
            java.util.Set<String> a = new java.util.HashSet<>();
            for (android.content.pm.ApplicationInfo ai : pm.getInstalledApplications(0)) a.add(ai.packageName);
            eq(l.contains("id.tinydroid.queries"), true); eq(a.contains("id.tinydroid.queries"), true);
        });
        s.test("packages that the manifest does not name", () -> {
            Google.no(PackageManager.NameNotFoundException.class, () -> pm.getPackageInfo("id.tinydroid.hidden", 0));
            Google.no(PackageManager.NameNotFoundException.class, () -> pm.getApplicationInfo("id.tinydroid.hidden", 0));
            eq(pm.getLaunchIntentForPackage("id.tinydroid.hidden"), null);
            java.util.Set<String> l = new java.util.HashSet<>();
            for (android.content.pm.PackageInfo p : pm.getInstalledPackages(0)) l.add(p.packageName);
            eq(l.contains("id.tinydroid.hidden"), false);
            Google.no(IllegalArgumentException.class, () -> pm.getInstallerPackageName("id.tinydroid.hidden"));
            Google.no(IllegalArgumentException.class, () -> pm.getApplicationEnabledSetting("id.tinydroid.hidden"));
        });
        s.test("a package that comes and goes while the app stays", () -> {
            // the caller of these answers stays alive the whole time: its manifest keeps naming the
            // package, and who is installed changes out from under it through the installer
            String me = s.getPackageName(), gone = "id.tinydroid.suite.GONE", back = "id.tinydroid.suite.BACK";
            java.io.File keep = new java.io.File(s.getFilesDir(), "queries.apk");
            byte[] bytes;
            try (java.io.InputStream i = new java.io.FileInputStream(new java.io.File(pm.getPackageInfo("id.tinydroid.queries", 0).applicationInfo.sourceDir))) { bytes = Suite.all(i); }
            BroadcastReceiver hear = new BroadcastReceiver() { public void onReceive(Context c, Intent i) {
                if (i.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE) == PackageInstaller.STATUS_PENDING_USER_ACTION) s.startActivity((Intent) i.getParcelableExtra(Intent.EXTRA_INTENT));
            }};
            IntentFilter picks = new IntentFilter(gone); picks.addAction(back);
            s.registerReceiver(hear, picks);
            // it goes away, so that the manifest still names it and it is not there any more
            pm.getPackageInstaller().uninstall("id.tinydroid.queries", android.app.PendingIntent.getBroadcast(s, 0, new Intent(gone).setPackage(me), 0).getIntentSender());
            Touch.tap(s, "Uninstall");
            int w = 0;
            for (; w < 100; w++) { try { Thread.sleep(100); pm.getPackageInfo("id.tinydroid.queries", 0); } catch (PackageManager.NameNotFoundException e) { break; } }
            if (w == 100) throw new AssertionError("the removed package stayed visible");
            // and it comes back through a session of the installer
            PackageInstaller pi = pm.getPackageInstaller();
            int id = pi.createSession(new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL));
            PackageInstaller.Session q = pi.openSession(id);
            try (java.io.OutputStream o = q.openWrite("queries.apk", 0, bytes.length)) { o.write(bytes); }
            q.commit(android.app.PendingIntent.getBroadcast(s, 1, new Intent(back).setPackage(me), 0).getIntentSender());
            Touch.tap(s, "Install");
            for (w = 0; w < 100; w++) { try { Thread.sleep(100); try { eq(pm.getPackageInfo("id.tinydroid.queries", 0).packageName, "id.tinydroid.queries"); break; } catch (PackageManager.NameNotFoundException e) { } } catch (InterruptedException x) { } }
            if (w == 100) throw new AssertionError("the package did not come back");
            eq(pm.getLaunchIntentForPackage("id.tinydroid.queries") != null, true);
            s.unregisterReceiver(hear);
            keep.delete();
        });
    }
}
