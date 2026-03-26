package com.code.files.utils;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.util.Log;

import androidx.appcompat.app.AlertDialog;

import com.bigtvbox.mobile.R;
import com.code.files.models.CommonModels;
import com.code.files.network.model.Channel;
import com.code.files.network.model.CommonModel;

import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static android.content.Context.ACTIVITY_SERVICE;

public class HelperUtils {
    private Activity activity;

    public HelperUtils(Activity activity) {
        this.activity = activity;
    }

    public boolean isVpnConnectionAvailable(){
        String iface = "";
        try {
            for (NetworkInterface networkInst : Collections.list(NetworkInterface.getNetworkInterfaces())){
                if (networkInst.isUp())
                    iface = networkInst.getName();
                if ( iface.contains("tun") || iface.contains("ppp") || iface.contains("pptp")) {
                    return true;
                }
            }


        }catch (SocketException e){
            e.printStackTrace();
        }
        return false;
    }

    public ApplicationInfo getRestrictApp() {
        ApplicationInfo restrictPackageInfo = null;
        final PackageManager pm = activity.getPackageManager();
        //get a list of installed apps.
        List<ApplicationInfo> packages = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        for (ApplicationInfo packageInfo : packages) {
            if (packageInfo.packageName.equals("com.guoshi.httpcanary") ||
                    packageInfo.packageName.equals("app.greyshirts.sslcapture") ||
                    packageInfo.packageName.equals("com.guoshi.httpcanary.premium") ||
                    packageInfo.packageName.equals("com.minhui.networkcapture.pro") ||
                    packageInfo.packageName.equals("com.minhui.networkcapture") ||
                    packageInfo.packageName.equals("com.egorovandreyrm.pcapremote") ||
                    packageInfo.packageName.equals("com.packagesniffer.frtparlak") ||
                    packageInfo.packageName.equals("jp.co.taosoftware.android.packetcapture") ||
                    packageInfo.packageName.equals("com.emanuelef.remote_capture") ||
                    packageInfo.packageName.equals("com.minhui.wifianalyzer") ||
                    packageInfo.packageName.equals("com.evbadroid.proxymon") ||
                    packageInfo.packageName.equals("com.evbadroid.wicapdemo") ||
                    packageInfo.packageName.equals("com.evbadroid.wicap") ||
                    packageInfo.packageName.equals("com.luckypatchers.luckypatcherinstaller") ||
                    packageInfo.packageName.equals("ru.UbLBBRLf.jSziIaUjL")) {
                //restrictPackageName = packageInfo.packageName;
                //restrictPackageName = packageInfo.loadLabel(activity.getPackageManager()).toString();
                restrictPackageInfo = packageInfo;
            }
        }

        return restrictPackageInfo;
    }

    public boolean isForeground( String myPackage){
        ActivityManager manager = (ActivityManager) activity.getSystemService(ACTIVITY_SERVICE);
        List< ActivityManager.RunningTaskInfo > runningTaskInfo = manager.getRunningTasks(1);

        ComponentName componentInfo = runningTaskInfo.get(0).topActivity;
        Log.e("123456", "Background Apps: " + componentInfo.getPackageName());
        return componentInfo != null && componentInfo.getPackageName().equals(myPackage);
    }

    public boolean isAppRunning(Context context, String packageName){
        ActivityManager activityManager = (ActivityManager) context.getSystemService(ACTIVITY_SERVICE);
        List<ActivityManager.RunningAppProcessInfo> processInfos = activityManager.getRunningAppProcesses();
        if (processInfos != null){
            for (ActivityManager.RunningAppProcessInfo processInfo : processInfos){
                if (processInfo.processName.equals(packageName)){
                    return true;
                }
            }
        }
        return false;
    }

    public void showWarningDialog(Activity context, String title, String message) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setIcon(R.drawable.ic_warning)
                .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        System.exit(0);
                        context.finish();
                    }
                })
                .setCancelable(false)
                .show();
    }

    /** Orden descendente por fecha de estreno (más recientes primero). releaseDate en formato DD/MM/YY o similar. */
    public static void sortCommonModelsByReleaseDateDesc(List<CommonModels> items) {
        if (items == null || items.size() <= 1) return;
        Collections.sort(items, new Comparator<CommonModels>() {
            @Override
            public int compare(CommonModels a, CommonModels b) {
                if (a == b) return 0;
                if (a == null) return 1;
                if (b == null) return -1;
                String d1 = a.getReleaseDate() != null ? a.getReleaseDate() : "";
                String d2 = b.getReleaseDate() != null ? b.getReleaseDate() : "";
                return parseDateForSort(d2).compareTo(parseDateForSort(d1));
            }
        });
    }

    /** Parsea fecha DD/MM/YY o YYYY-MM-DD para ordenación. Devuelve Long para comparar. */
    private static Long parseDateForSort(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) return 0L;
        try {
            String s = dateStr.trim();
            if (s.matches("\\d{1,2}/\\d{1,2}/\\d{2,4}")) {
                String[] p = s.split("/");
                int day = Integer.parseInt(p[0]);
                int month = Integer.parseInt(p[1]);
                int year = Integer.parseInt(p[2]);
                if (year < 100) year += 2000;
                return year * 10000L + month * 100L + day;
            }
            if (s.matches("\\d{4}-\\d{2}-\\d{2}.*")) {
                String[] p = s.split("-");
                int year = Integer.parseInt(p[0]);
                int month = Integer.parseInt(p[1]);
                int day = Integer.parseInt(p[2].replaceAll("[^0-9].*", ""));
                return year * 10000L + month * 100L + day;
            }
        } catch (Exception ignored) {}
        return 0L;
    }

    /** Orden ascendente por título (A-Z), con números naturales: "Nombre 1", "Nombre 2", "Nombre 10". */
    public static void sortCommonModelsByTitleAsc(List<CommonModels> items) {
        if (items == null || items.size() <= 1) return;
        items.sort(new Comparator<CommonModels>() {
            @Override
            public int compare(CommonModels a, CommonModels b) {
                if (a == b) return 0;
                if (a == null) return 1;
                if (b == null) return -1;
                return compareTitlesNaturally(a.getTitle(), b.getTitle());
            }
        });
    }

    /** Igual para modelo de red (búsqueda). */
    public static void sortNetworkCommonModelByTitleAsc(List<CommonModel> items) {
        if (items == null || items.size() <= 1) return;
        items.sort(new Comparator<CommonModel>() {
            @Override
            public int compare(CommonModel a, CommonModel b) {
                if (a == b) return 0;
                if (a == null) return 1;
                if (b == null) return -1;
                return compareTitlesNaturally(a.getTitle(), b.getTitle());
            }
        });
    }

    private static int compareTitlesNaturally(String t1, String t2) {
        String s1 = t1 == null ? "" : t1.trim();
        String s2 = t2 == null ? "" : t2.trim();
        if (s1.isEmpty() && s2.isEmpty()) return 0;
        if (s1.isEmpty()) return 1;
        if (s2.isEmpty()) return -1;
        String base1 = stripTrailingDigits(s1);
        String base2 = stripTrailingDigits(s2);
        int cmpBase = base1.compareToIgnoreCase(base2);
        if (cmpBase != 0) return cmpBase;
        Integer n1 = extractTrailingNumber(s1);
        Integer n2 = extractTrailingNumber(s2);
        if (n1 != null && n2 != null) return n1.compareTo(n2);
        if (n1 != null) return -1;
        if (n2 != null) return 1;
        return s1.compareToIgnoreCase(s2);
    }

    private static String stripTrailingDigits(String value) {
        int i = value.length() - 1;
        while (i >= 0 && Character.isWhitespace(value.charAt(i))) i--;
        int end = i;
        while (i >= 0 && Character.isDigit(value.charAt(i))) i--;
        if (end == i) return value.trim();
        return value.substring(0, i + 1).trim();
    }

    private static Integer extractTrailingNumber(String value) {
        int i = value.length() - 1;
        while (i >= 0 && Character.isWhitespace(value.charAt(i))) i--;
        int end = i;
        while (i >= 0 && Character.isDigit(value.charAt(i))) i--;
        if (end == i) return null;
        try {
            return Integer.parseInt(value.substring(i + 1, end + 1));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Ordena canales por fecha descendente (updated_at, created_at, o fecha en tv_name).
     *  Usado en "Explora los últimos programas" para mostrar los 6 directos más recientes.
     */
    public static void sortChannelsByDateDesc(List<Channel> channels) {
        if (channels == null || channels.size() <= 1) return;
        Collections.sort(channels, new Comparator<Channel>() {
            @Override
            public int compare(Channel a, Channel b) {
                if (a == b) return 0;
                if (a == null) return 1;
                if (b == null) return -1;
                String dateA = a.getUpdatedAt() != null ? a.getUpdatedAt() : a.getCreatedAt();
                String dateB = b.getUpdatedAt() != null ? b.getUpdatedAt() : b.getCreatedAt();
                if (dateA == null) dateA = "";
                if (dateB == null) dateB = "";
                int cmp = dateB.compareTo(dateA);
                if (cmp != 0) return cmp;
                long idA = safeParseLong(a.getLiveTvId());
                long idB = safeParseLong(b.getLiveTvId());
                return Long.compare(idB, idA);
            }
        });
    }

    private static long safeParseLong(String value) {
        if (value == null) return 0L;
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

}
