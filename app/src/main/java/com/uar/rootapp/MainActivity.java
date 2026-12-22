package com.uar.rootapp;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

import rikka.shizuku.Shizuku;
import rikka.shizuku.ShizukuRemoteProcess;

/**
 * GPU Root Helper (Shizuku shell mode) -- v4
 *  顶部: Shizuku 连接状态; 未连接时显示「连接」按钮; ActionBar 右上角溢出菜单「解锁BL」
 *  下方: 铺满剩余空间的 root 状态面板
 *      - 无 root: 「一键执行」按钮 (手动触发, 永不自动执行)
 *      - 已有 root: 绿色「已有 root 权限」状态
 *  解锁BL: 4 个连续风险/免责弹窗 (每个强制阅读 2 秒倒计时, 确认红/取消绿) -> 执行解锁
 */
public class MainActivity extends Activity {

    private static final int C_BG = 0xFFF2F4F8;
    private static final int C_CARD = 0xFFFFFFFF;
    private static final int C_STROKE = 0xFFE4E7EE;
    private static final int C_TITLE = 0xFF1B1F27;
    private static final int C_SUB = 0xFF6B7280;
    private static final int C_BLUE = 0xFF2F6BFF;
    private static final int C_RED = 0xFFE5484D;
    private static final int C_RED_DARK = 0xFFB42318;
    private static final int C_RED_BG = 0xFFFFF6F6;
    private static final int C_RED_BG_SEL = 0xFFFFE7E7;
    private static final int C_RED_STROKE = 0xFFEFB9B9;
    private static final int C_GREEN_BTN = 0xFF1FA463;
    private static final int C_GREEN = 0xFF12A150;
    private static final int C_GREEN_DARK = 0xFF0B7A3E;
    private static final int C_GREEN_BG = 0xFFE7F8EE;
    private static final int C_GREEN_STROKE = 0xFFB9E6CB;
    private static final int C_GRAY = 0xFF9AA1AC;

    private static final String PREF = "uar_state";
    private static final String SHIZUKU_PKG = "moe.shizuku.privileged.api";
    private static final int MENU_UNLOCK_BL = 1001;
    private static final int MENU_RELOCK_BL = 1002;
    /* 内测开关：源码编译默认 true（可见「回锁BL」）；对外发布版编译为 false（隐藏）。
     * 回锁 BL 属于高风险实验功能，不随 release APK 分发。 */
    private static final boolean INTERNAL_BUILD = true;
    private static final String ROOT_HINT_TEXT = "⚠ 提示：获取过程中手机可能会重启，重启即说明本次获取临时 root 失败（并非成功），请重新打开应用后再试。\n正常成功获取临时 root 不会导致重启。";
    private static final String ROOT_HINT_GPU = "⚠ 提示：获取过程中手机可能会重启，重启即说明本次获取临时 root 失败（并非成功），请重新打开应用后再试。\n该方案为 GPU 提权，脚本会自动重试；正常成功获取临时 root 不会导致重启。";
    private static final String ROOT_HINT_GHOST = "⚠ 提示：获取过程中手机可能会重启，重启即说明本次获取临时 root 失败（并非成功），请重新打开应用后再试。\n该方案为 GhostLock 内核提权，脚本会自动重试；正常成功获取临时 root 不会导致重启。";
    private static final String ROOT_HINT_UAR = "⚠ 提示：获取过程中手机可能会重启，重启即说明本次获取临时 root 失败（并非成功），请重新打开应用后再试。\n该方案为 UAR 内核提权，单次点击仅尝试一次；失败多为内核 panic 重启，需重启手机并重新连接 Shizuku 后再试；正常成功获取临时 root 不会导致重启。";

    private static final String METHOD_GPU = "gpu";
    private static final String METHOD_GHOST = "ghost";
    private static final String METHOD_UAR = "uar";
    private static final int C_BLUE_BG = 0xFFEAF2FF;

    private static final String GHOST_TITLE = "GhostLock 内核提权";
    private static final String GHOST_DETAIL =
            "利用漏洞：CVE-2026-43499（Linux 内核提权）\n"
            + "综合成功率：70%\n"
            + "综合平均时间：约 25.8 秒";
    private static final String GPU_TITLE = "GPU 图形提权";
    private static final String GPU_DETAIL =
            "利用漏洞：CVE-2025-21479（Qualcomm GPU 提权）\n"
            + "综合成功率：50%\n"
            + "综合平均时间：约 59.4 秒";
    private static final String UAR_TITLE = "UAR 内核提权";
    private static final String UAR_TAG = "【不推荐】";
    private static final String UAR_DETAIL =
            "利用漏洞：CVE-2026-143204（Linux 内核 TCP UAF）\n"
            + "综合成功率：30%\n"
            + "综合平均时间：约 11.7 秒";

    private static final String[] RISK_TITLES = {
            "⚠ 风险提示 1/5 · 指定机型",
            "⚠ 风险提示 2/5 · 指定系统版本",
            "⚠ 风险提示 3/5 · 清空所有数据",
            "⚠ 风险提示 4/5 · 设备损坏说明",
            "⚖ 免责声明 5/5"
    };
    private static final String[] RISK_MESSAGES = {
            "本操作当前仅在指定手机上验证通过：iQOO 11 Pro（V2254A / PD2254D）。\n\n在其他任何机型或设备上执行，都可能造成设备永久损坏、无法开机；其他机型大概率变砖。请确认您手中的设备就是这台指定手机。",
            "本操作仅在前述手机的指定系统版本上验证通过：OriginOS 5（Android 15，系统版本号 15.2.12.2，内核版本 5.15.178-g3dc7c01077b8-dirty）。\n\n其他手机或系统版本不符时，devinfo 布局与引导流程可能不同，强行执行可能导致设备无法开机；其他机型、其他系统版本大概率变砖。",
            "解锁 Bootloader 会清空手机上的所有数据，包括照片、联系人、短信、应用、聊天记录及内部存储文件，且无法恢复。\n\n重要数据务必提前做好备份！\n\n清除数据后设备会自动重启并进入首次开机引导，需要重新完成开机设置。",
            "若重启后出现设备已损坏（系统损坏）的提示，这是同型号、同系统版本手机在预期内的中间过程。\n\n正常情况下不会出现该提示，因为程序会在重启前自动清除数据。\n\n若确实出现，请手动选择“清除全部数据”（切勿选择“修复系统”），即可正常开机。该提示作为程序在非预期情况下清除数据不彻底时的保底处理指引。",
            "本软件及解锁功能按“现状”提供，不附带任何明示或暗示的担保。您理解并同意：执行解锁操作完全出于您的自愿，由此导致的设备损坏、无法开机、数据丢失、保修失效或其他任何直接或间接损失，均由您自行承担，开发者不承担任何责任。\n\n点击“确认”即表示您已完整阅读、理解并同意以上全部风险提示与免责声明。"
    };

    private Handler handler = new Handler(Looper.getMainLooper());

    private boolean executing = false;
    private boolean unlockRunning = false;
    private boolean precheckRunning = false;
    private boolean lastConnected = false;
    private boolean lastGranted = false;
    private boolean rootActive = false;
    private String rootInfo = "";
    private String runMessage = "";
    private boolean rootCheckBusy = false;

    private View dot;
    private TextView tvConnState;
    private TextView tvConnSub;
    private Button btnConnect;
    private LinearLayout rootPanel;
    private TextView tvRootTitle;
    private TextView tvRootSub;
    private Button btnExecute;
    private ProgressBar progress;
    private TextView tvRunStatus;
    private TextView tvRootHint;
    private TextView tvMethodHeader;
    private LinearLayout methodSelector;
    private LinearLayout cardGhost;
    private LinearLayout cardGpu;
    private LinearLayout cardUar;
    private TextView tvGhostTitle;
    private TextView tvGhostDetail;
    private TextView tvGpuTitle;
    private TextView tvGpuDetail;
    private TextView tvUarTitle;
    private TextView tvUarDetail;
    private String selectedMethod = METHOD_GHOST;

    private Dialog unlockProgressDialog;
    private TextView unlockProgressTitle;
    private TextView unlockProgressText;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            refreshShizukuState();
            handler.postDelayed(this, 1000);
        }
    };

    /* ------------------------------------------------------------------ */
    /* helpers                                                             */
    /* ------------------------------------------------------------------ */

    private int dp(float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                getResources().getDisplayMetrics()));
    }

    private GradientDrawable roundRect(int color, float radiusDp, int strokeDp, int strokeColor) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) {
            g.setStroke(Math.max(1, dp(strokeDp)), strokeColor);
        }
        return g;
    }

    private GradientDrawable circle(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        return g;
    }

    private static final class RootResult {
        boolean queried = false;
        boolean active = false;
        String info = "";
        String boot = "";
    }

    private static ShizukuRemoteProcess newProcess(String[] cmd) throws Exception {
        Method m = Shizuku.class.getDeclaredMethod("newProcess",
                String[].class, String[].class, String.class);
        m.setAccessible(true);
        return (ShizukuRemoteProcess) m.invoke(null, cmd, null, "/data/local/tmp");
    }

    private String runShell(String script) {
        try {
            ShizukuRemoteProcess p = newProcess(new String[]{"/system/bin/sh", "-c", script});
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) {
                sb.append(line).append('\n');
            }
            r.close();
            p.waitFor();
            return sb.toString();
        } catch (Throwable t) {
            return null;
        }
    }

    /* ------------------------------------------------------------------ */
    /* preferences / boot id                                               */
    /* ------------------------------------------------------------------ */

    private SharedPreferences prefs() {
        return getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    private String readBootId() {
        try {
            BufferedReader br = new BufferedReader(new FileReader("/proc/sys/kernel/random/boot_id"));
            String s = br.readLine();
            br.close();
            return (s == null) ? null : s.trim();
        } catch (Throwable t) {
            return null;
        }
    }

    private void loadRootCache() {
        SharedPreferences p = prefs();
        boolean cached = p.getBoolean("root_active", false);
        String cb = p.getString("root_boot", "");
        String info = p.getString("root_info", "");
        String cur = readBootId();
        if (cached && (cur == null || cur.equals(cb))) {
            rootActive = true;
            rootInfo = info == null ? "" : info;
            return;
        }
        rootActive = false;
        rootInfo = "";
    }

    private void saveRootState(boolean active, String info, String boot) {
        prefs().edit()
                .putBoolean("root_active", active)
                .putString("root_info", info == null ? "" : info)
                .putString("root_boot", boot == null ? "" : boot)
                .apply();
    }

    /* ------------------------------------------------------------------ */
    /* Activity lifecycle                                                  */
    /* ------------------------------------------------------------------ */

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
        try {
            String m = prefs().getString("root_method", METHOD_GHOST);
            if (METHOD_GPU.equals(m) || METHOD_GHOST.equals(m) || METHOD_UAR.equals(m)) {
                selectedMethod = m;
            }
        } catch (Throwable t) {
        }
        loadRootCache();
        refreshShizukuState();
        render();
        handler.postDelayed(ticker, 500);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshShizukuState();
        render();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(ticker);
        dismissUnlockProgress();
        super.onDestroy();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuItem item = menu.add(Menu.NONE, MENU_UNLOCK_BL, Menu.NONE, "解锁BL");
        item.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        if (INTERNAL_BUILD) {
            MenuItem relock = menu.add(Menu.NONE, MENU_RELOCK_BL, Menu.NONE, "回锁BL（内测）");
            relock.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == MENU_UNLOCK_BL) {
            if (unlockRunning || executing || precheckRunning) {
                Toast.makeText(this, "正在执行中，请稍候", Toast.LENGTH_SHORT).show();
                return true;
            }
            startUnlockPrecheck();
            return true;
        }
        if (id == MENU_RELOCK_BL && INTERNAL_BUILD) {
            if (unlockRunning || executing || precheckRunning) {
                Toast.makeText(this, "正在执行中，请稍候", Toast.LENGTH_SHORT).show();
                return true;
            }
            showRelockWarning();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /* ------------------------------------------------------------------ */
    /* UI construction                                                     */
    /* ------------------------------------------------------------------ */

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(C_BG);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        root.setFitsSystemWindows(true);
        setContentView(root);

        /* ---------------- 顶部：Shizuku 连接状态 ---------------- */
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setBackground(roundRect(C_CARD, 18, 1, C_STROKE));
        top.setPadding(dp(16), dp(14), dp(14), dp(14));
        top.setElevation(dp(2));
        root.addView(top, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        dot = new View(this);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(11), dp(11));
        dlp.setMargins(0, 0, dp(10), 0);
        top.addView(dot, dlp);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        top.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        tvConnState = new TextView(this);
        tvConnState.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tvConnState.setTypeface(Typeface.DEFAULT_BOLD);
        tvConnState.setTextColor(C_TITLE);
        texts.addView(tvConnState);

        tvConnSub = new TextView(this);
        tvConnSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvConnSub.setTextColor(C_SUB);
        tvConnSub.setPadding(0, dp(2), 0, 0);
        texts.addView(tvConnSub);

        btnConnect = new Button(this);
        btnConnect.setText("连接");
        btnConnect.setAllCaps(false);
        btnConnect.setTextColor(Color.WHITE);
        btnConnect.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btnConnect.setTypeface(Typeface.DEFAULT_BOLD);
        btnConnect.setBackground(roundRect(C_BLUE, 12, 0, 0));
        btnConnect.setPadding(dp(18), 0, dp(18), 0);
        btnConnect.setMinWidth(0);
        btnConnect.setMinimumWidth(0);
        btnConnect.setMinHeight(0);
        btnConnect.setMinimumHeight(0);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(38));
        top.addView(btnConnect, blp);
        btnConnect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onConnectClicked();
            }
        });

        /* ---------------- 下方：root 状态面板（铺满剩余空间） ---------------- */
        rootPanel = new LinearLayout(this);
        rootPanel.setOrientation(LinearLayout.VERTICAL);
        rootPanel.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL);
        rootPanel.setBackground(roundRect(C_CARD, 20, 1, C_STROKE));
        rootPanel.setPadding(dp(20), dp(16), dp(20), dp(16));
        ScrollView rootScroll = new ScrollView(this);
        rootScroll.setFillViewport(true);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        plp.setMargins(0, dp(12), 0, 0);
        root.addView(rootScroll, plp);
        rootScroll.addView(rootPanel, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        tvRootTitle = new TextView(this);
        tvRootTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        tvRootTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvRootTitle.setGravity(Gravity.CENTER);
        tvRootTitle.setTextColor(C_TITLE);
        rootPanel.addView(tvRootTitle);

        tvRootSub = new TextView(this);
        tvRootSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tvRootSub.setTextColor(C_SUB);
        tvRootSub.setGravity(Gravity.CENTER);
        tvRootSub.setLineSpacing(0, 1.15f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.setMargins(0, dp(8), 0, 0);
        rootPanel.addView(tvRootSub, slp);

        /* ---------------- 临时 root 方案选择框（仅无 root 时显示） ---------------- */
        tvMethodHeader = new TextView(this);
        tvMethodHeader.setText("临时root方案（点击切换）");
        tvMethodHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvMethodHeader.setTextColor(C_SUB);
        tvMethodHeader.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams mhlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mhlp.setMargins(0, dp(12), 0, 0);
        rootPanel.addView(tvMethodHeader, mhlp);

        methodSelector = new LinearLayout(this);
        methodSelector.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams mslp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mslp.setMargins(0, dp(8), 0, 0);
        rootPanel.addView(methodSelector, mslp);

        cardGhost = buildMethodCard(METHOD_GHOST);
        methodSelector.addView(cardGhost, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        cardGpu = buildMethodCard(METHOD_GPU);
        LinearLayout.LayoutParams cplp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cplp.setMargins(0, dp(6), 0, 0);
        methodSelector.addView(cardGpu, cplp);

        cardUar = buildMethodCard(METHOD_UAR);
        LinearLayout.LayoutParams culp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        culp.setMargins(0, dp(6), 0, 0);
        methodSelector.addView(cardUar, culp);

        btnExecute = new Button(this);
        btnExecute.setText("一键执行");
        btnExecute.setAllCaps(false);
        btnExecute.setTextColor(Color.WHITE);
        btnExecute.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        btnExecute.setTypeface(Typeface.DEFAULT_BOLD);
        btnExecute.setBackground(roundRect(C_BLUE, 16, 0, 0));
        btnExecute.setMinWidth(0);
        btnExecute.setMinimumWidth(0);
        btnExecute.setMinHeight(0);
        btnExecute.setMinimumHeight(0);
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56));
        elp.setMargins(0, dp(14), 0, 0);
        rootPanel.addView(btnExecute, elp);
        btnExecute.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onExecuteClicked();
            }
        });

        progress = new ProgressBar(this);
        progress.setIndeterminate(true);
        LinearLayout.LayoutParams prlp = new LinearLayout.LayoutParams(dp(34), dp(34));
        prlp.setMargins(0, dp(18), 0, 0);
        rootPanel.addView(progress, prlp);

        tvRunStatus = new TextView(this);
        tvRunStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvRunStatus.setTextColor(C_SUB);
        tvRunStatus.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams rslp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rslp.setMargins(0, dp(8), 0, 0);
        rootPanel.addView(tvRunStatus, rslp);

        tvRootHint = new TextView(this);
        tvRootHint.setText(ROOT_HINT_TEXT);
        tvRootHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvRootHint.setTextColor(0xFFB45309);
        tvRootHint.setGravity(Gravity.CENTER);
        tvRootHint.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.setMargins(0, dp(14), 0, 0);
        rootPanel.addView(tvRootHint, hlp);
    }

    /* ------------------------------------------------------------------ */
    /* 方案选择卡片                                                         */
    /* ------------------------------------------------------------------ */

    private LinearLayout buildMethodCard(final String key) {
        final boolean ghost = METHOD_GHOST.equals(key);
        final boolean uar = METHOD_UAR.equals(key);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(8), dp(14), dp(8));
        card.setBackground(roundRect(C_CARD, 14, 1, C_STROKE));

        TextView title = new TextView(this);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(C_TITLE);
        title.setText(uar ? buildUarTitle(false) : (ghost ? GHOST_TITLE : GPU_TITLE));
        card.addView(title);

        TextView detail = new TextView(this);
        detail.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        detail.setTextColor(C_SUB);
        detail.setLineSpacing(dp(1), 1.08f);
        detail.setText(uar ? UAR_DETAIL : (ghost ? GHOST_DETAIL : GPU_DETAIL));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.setMargins(0, dp(4), 0, 0);
        card.addView(detail, dlp);

        if (uar) {
            tvUarTitle = title;
            tvUarDetail = detail;
        } else if (ghost) {
            tvGhostTitle = title;
            tvGhostDetail = detail;
        } else {
            tvGpuTitle = title;
            tvGpuDetail = detail;
        }
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (executing || unlockRunning) {
                    return;
                }
                if (!key.equals(selectedMethod)) {
                    selectedMethod = key;
                    prefs().edit().putString("root_method", selectedMethod).apply();
                    render();
                }
            }
        });
        return card;
    }

    private void styleMethodCard(LinearLayout card, TextView title, boolean selected) {
        if (card == null) {
            return;
        }
        card.setBackground(roundRect(selected ? C_BLUE_BG : C_CARD, 14, selected ? 2 : 1,
                selected ? C_BLUE : C_STROKE));
        if (title != null) {
            title.setTextColor(selected ? C_BLUE : C_TITLE);
        }
    }

    private CharSequence buildUarTitle(boolean selected) {
        SpannableStringBuilder sb = new SpannableStringBuilder();
        if (selected) {
            sb.append("\u2713 ");
        }
        sb.append(UAR_TITLE).append(' ');
        int tagStart = sb.length();
        sb.append(UAR_TAG);
        sb.setSpan(new ForegroundColorSpan(C_RED), tagStart, sb.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return sb;
    }

    /* 第三个方案（UAR）不推荐样式：淡红底/红描边 + 红色【不推荐】标记，仍可选中 */
    private void styleUarCard(LinearLayout card, TextView title, boolean selected) {
        if (card == null) {
            return;
        }
        card.setBackground(roundRect(selected ? C_RED_BG_SEL : C_RED_BG, 14, selected ? 2 : 1,
                selected ? C_RED : C_RED_STROKE));
        if (title != null) {
            title.setTextColor(C_TITLE);
        }
    }

    /* ------------------------------------------------------------------ */
    /* 顶部：Shizuku 状态与「连接」按钮                                     */
    /* ------------------------------------------------------------------ */

    private void onConnectClicked() {
        boolean connected = false;
        try {
            connected = Shizuku.pingBinder();
        } catch (Throwable t) {
        }
        if (connected) {
            refreshShizukuState();
            return;
        }
        try {
            Intent it = getPackageManager().getLaunchIntentForPackage(SHIZUKU_PKG);
            if (it != null) {
                it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(it);
                Toast.makeText(this, "请在 Shizuku 中启动服务后返回本应用", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "未安装 Shizuku", Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable t) {
            Toast.makeText(this, "无法打开 Shizuku：" + t, Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshShizukuState() {
        boolean connected = false;
        boolean granted = false;
        try {
            connected = Shizuku.pingBinder();
        } catch (Throwable t) {
        }
        if (connected) {
            try {
                granted = Shizuku.checkSelfPermission() == 0;
            } catch (Throwable t) {
            }
        }

        if (connected) {
            dot.setBackground(circle(C_GREEN));
            tvConnState.setText("Shizuku 已连接");
            tvConnState.setTextColor(C_TITLE);
            tvConnSub.setText(!granted ? "已连接，尚未授权（执行时请点“始终允许”）"
                    : (rootActive ? "已连接 · 已授权" : "已授权，可一键执行"));
            btnConnect.setVisibility(View.GONE);
        } else {
            dot.setBackground(circle(C_GRAY));
            tvConnState.setText("Shizuku 未连接");
            tvConnState.setTextColor(0xFF7A8290);
            tvConnSub.setText("请启动 Shizuku 服务后点击连接");
            btnConnect.setVisibility(View.VISIBLE);
        }

        boolean changed = (connected != lastConnected) || (granted != lastGranted);
        lastConnected = connected;
        lastGranted = granted;
        if (changed) {
            if (connected && granted && !executing) {
                runRootCheckAsync();
            } else if (!(connected && granted)) {
                loadRootCache();
                render();
            }
        }
    }

    /* ------------------------------------------------------------------ */
    /* root 状态检测                                                        */
    /* ------------------------------------------------------------------ */

    private RootResult queryRootShell() {
        RootResult rr = new RootResult();
        try {
            String sh = "B=$(cat /proc/sys/kernel/random/boot_id 2>/dev/null); echo \"BOOT:$B\"; "
                    + "if [ -x /data/local/tmp/uar_rootme ]; then "
                    + "echo \"ROOT:$(echo id | /data/local/tmp/uar_rootme 2>/dev/null)\"; fi; "
                    + "echo \"DONE\"";
            ShizukuRemoteProcess p = newProcess(new String[]{"/system/bin/sh", "-c", sh});
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) {
                sb.append(line).append('\n');
            }
            r.close();
            p.waitFor();
            rr.queried = true;
            String[] lines = sb.toString().split("\n");
            for (int i = 0; i < lines.length; i++) {
                String l = lines[i].trim();
                if (l.startsWith("BOOT:")) {
                    rr.boot = l.substring(5).trim();
                } else if (l.startsWith("ROOT:")) {
                    String v = l.substring(5).trim();
                    if (v.indexOf("uid=0") >= 0) {
                        rr.active = true;
                        rr.info = v;
                    }
                }
            }
        } catch (Throwable t) {
            rr.queried = false;
        }
        return rr;
    }

    private void runRootCheckAsync() {
        if (rootCheckBusy || executing) {
            return;
        }
        rootCheckBusy = true;
        new Thread(new Runnable() {
            @Override
            public void run() {
                final RootResult rr = queryRootShell();
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        rootCheckBusy = false;
                        if (rr.queried) {
                            rootActive = rr.active;
                            rootInfo = rr.info;
                            saveRootState(rr.active, rr.info, rr.boot);
                        } else {
                            loadRootCache();
                        }
                        if (!executing) {
                            render();
                        }
                    }
                });
            }
        }).start();
    }

    /* ------------------------------------------------------------------ */
    /* 一键执行（临时 root）                                                */
    /* ------------------------------------------------------------------ */

    private void onExecuteClicked() {
        if (executing || unlockRunning) {
            return;
        }
        boolean connected = false;
        try {
            connected = Shizuku.pingBinder();
        } catch (Throwable t) {
        }
        if (!connected) {
            runMessage = "Shizuku 未连接，请先点击右上角“连接”";
            render();
            return;
        }
        final String method = selectedMethod;
        if (METHOD_UAR.equals(method)) {
            showUarWarningDialog(method);
            return;
        }
        startExecute(method);
    }

    private void startExecute(final String method) {
        if (executing || unlockRunning) {
            return;
        }
        executing = true;
        runMessage = "准备中…";
        render();
        new Thread(new Runnable() {
            @Override
            public void run() {
                doExecute(method);
            }
        }).start();
    }

    /* ------------------------------------------------------------------ */
    /* 第三方案（UAR）额外弹窗：绿【取消】 / 红【我以知晓并继续】          */
    /* ------------------------------------------------------------------ */

    private void showUarWarningDialog(final String method) {
        if (isFinishing()) {
            return;
        }
        final Dialog d = new Dialog(this);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setCancelable(true);
        d.setCanceledOnTouchOutside(false);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(roundRect(C_CARD, 20, 0, 0));
        box.setPadding(dp(22), dp(22), dp(22), dp(18));

        TextView title = new TextView(this);
        title.setText("\u26A0 UAR 方案不推荐使用");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(C_RED_DARK);
        box.addView(title);

        TextView msg = new TextView(this);
        msg.setText("UAR 方案（CVE-2026-143204）实测综合成功率仅约 30%，且已确认获取临时 root 后存在以下问题：\n\n"
                + "· 手机可能会明显变卡；\n"
                + "· 每次从熄屏到亮屏都需要更长时间；\n"
                + "· 在开发者选项中手动关闭「USB 调试」，会直接导致手机崩溃重启，并丢失临时 root。\n\n"
                + "如非必要，建议改用 GhostLock 或 GPU 方案。是否仍要使用 UAR 方案获取临时 root？");
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        msg.setTextColor(0xFF374151);
        msg.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.setMargins(0, dp(12), 0, 0);
        box.addView(msg, mlp);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.setMargins(0, dp(20), 0, 0);
        box.addView(btnRow, rlp);

        final Button cancel = new Button(this);
        cancel.setText("取消");
        cancel.setAllCaps(false);
        cancel.setTextColor(Color.WHITE);
        cancel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        cancel.setTypeface(Typeface.DEFAULT_BOLD);
        cancel.setBackground(roundRect(C_GREEN_BTN, 12, 0, 0));
        cancel.setPadding(dp(4), 0, dp(4), 0);
        cancel.setMinWidth(0);
        cancel.setMinimumWidth(0);
        cancel.setMinHeight(0);
        cancel.setMinimumHeight(0);
        btnRow.addView(cancel, new LinearLayout.LayoutParams(0, dp(48), 1f));

        final Button go = new Button(this);
        go.setText("我以知晓并继续");
        go.setAllCaps(false);
        go.setTextColor(Color.WHITE);
        go.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        go.setTypeface(Typeface.DEFAULT_BOLD);
        go.setBackground(roundRect(C_RED, 12, 0, 0));
        go.setPadding(dp(2), 0, dp(2), 0);
        go.setMinWidth(0);
        go.setMinimumWidth(0);
        go.setMinHeight(0);
        go.setMinimumHeight(0);
        LinearLayout.LayoutParams gop = new LinearLayout.LayoutParams(0, dp(48), 1f);
        gop.setMargins(dp(10), 0, 0, 0);
        btnRow.addView(go, gop);

        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    d.dismiss();
                } catch (Throwable t) {
                }
                Toast.makeText(MainActivity.this, "已取消执行", Toast.LENGTH_SHORT).show();
            }
        });
        go.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    d.dismiss();
                } catch (Throwable t) {
                }
                startExecute(method);
            }
        });

        d.setContentView(box);
        d.show();
        Window w = d.getWindow();
        if (w != null) {
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            w.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private void setRunMessage(final String msg) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                runMessage = msg;
                render();
            }
        });
    }

    private void finishExecute(final String msg) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                executing = false;
                runMessage = msg;
                render();
            }
        });
    }

    private void doExecute(final String method) {
        try {
            final boolean ghost = METHOD_GHOST.equals(method);
            boolean granted = false;
            try {
                granted = Shizuku.checkSelfPermission() == 0;
            } catch (Throwable t) {
            }
            if (!granted) {
                setRunMessage("需要 Shizuku 授权：请在弹窗中点击“始终允许”");
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            Shizuku.requestPermission(1);
                        } catch (Throwable t) {
                        }
                    }
                });
                for (int i = 0; i < 240; i++) {
                    Thread.sleep(500);
                    boolean ok = false;
                    try {
                        ok = Shizuku.pingBinder() && Shizuku.checkSelfPermission() == 0;
                    } catch (Throwable t) {
                    }
                    if (ok) {
                        granted = true;
                        break;
                    }
                }
            }
            if (!granted) {
                finishExecute("未获得 Shizuku 授权，已取消");
                return;
            }

            setRunMessage(METHOD_UAR.equals(method)
                    ? "正在 shell 域执行 UAR 内核临时 root（单次尝试，请保持屏幕点亮；若手机重启即本次失败）…"
                    : (ghost
                        ? "正在 shell 域执行 GhostLock 内核临时 root（脚本内自动重试，请保持屏幕点亮；若手机重启即本次失败）…"
                        : "正在 shell 域执行 GPU 临时 root（自动重试中，请保持屏幕点亮；若手机重启即本次失败）…"));
            String libdir = getApplicationInfo().nativeLibraryDir;
            String script = libdir + "/libroot_script.so";
            ShizukuRemoteProcess p = newProcess(new String[]{
                    "/system/bin/sh", script, libdir, "/data/local/tmp", "200", method});
            final int code = p.waitFor();
            Thread.sleep(300);
            final RootResult rr = queryRootShell();
            if (rr.active) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        executing = false;
                        runMessage = "";
                        rootActive = true;
                        rootInfo = rr.info;
                        saveRootState(true, rr.info, rr.boot);
                        render();
                    }
                });
            } else if (METHOD_UAR.equals(method)) {
                finishExecute("脚本已结束（exit=" + code + "），未检测到 root；请重启手机并重连 Shizuku 后再试");
            } else {
                finishExecute("脚本已结束（exit=" + code + "），未检测到 root，可再次尝试");
            }
        } catch (final Throwable t) {
            finishExecute("执行出错：" + t);
        }
    }

    /* ------------------------------------------------------------------ */
    /* 解锁 BL 前置校验：已有临时 root 且 Bootloader 未解锁才进入风险弹窗   */
    /* ------------------------------------------------------------------ */

    private String getProp(String name) {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"/system/bin/getprop", name});
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line = r.readLine();
            r.close();
            p.waitFor();
            return (line == null) ? "" : line.trim();
        } catch (Throwable t) {
            return "";
        }
    }

    private void startUnlockPrecheck() {
        if (precheckRunning || unlockRunning || executing) {
            return;
        }
        precheckRunning = true;
        /* 立即给用户反馈：Shizuku 查询与 getprop 可能耗时 1~3 秒，先弹进度框避免“卡住”感 */
        showUnlockProgressTitled("正在检查", "正在检查设备状态，请稍候…");
        new Thread(new Runnable() {
            @Override
            public void run() {
                boolean connected = false;
                boolean granted = false;
                try {
                    connected = Shizuku.pingBinder();
                } catch (Throwable t) {
                }
                if (connected) {
                    try {
                        granted = Shizuku.checkSelfPermission() == 0;
                    } catch (Throwable t) {
                    }
                }

                /* 1) Bootloader 锁状态：优先本地 getprop（毫秒级，无需起 shell），读不到再走 Shizuku */
                String lockedProp = getProp("ro.boot.flash.locked");
                String vbs = getProp("ro.boot.verifiedbootstate");
                String devState = getProp("ro.boot.vbmeta.device_state");
                if ((lockedProp.length() == 0 || vbs.length() == 0 || devState.length() == 0)
                        && connected && granted) {
                    String out = runShell("getprop ro.boot.flash.locked; getprop ro.boot.verifiedbootstate; getprop ro.boot.vbmeta.device_state");
                    if (out != null) {
                        String[] arr = out.split("\n");
                        if (arr.length > 0 && lockedProp.length() == 0) lockedProp = arr[0].trim();
                        if (arr.length > 1 && vbs.length() == 0) vbs = arr[1].trim();
                        if (arr.length > 2 && devState.length() == 0) devState = arr[2].trim();
                    }
                }
                final boolean blUnlocked = "0".equals(lockedProp)
                        || "orange".equalsIgnoreCase(vbs)
                        || "unlocked".equalsIgnoreCase(devState);

                /* 2) 临时 root 状态：
                 *   快路径：rootActive 已为 true（界面已显示“已有 root 权限”，且 boot_id 一致）→ 直接认为有 root，
                 *           跳过耗时的 queryRootShell（需新起 shell 进程 + rootme 轮询）。
                 *   慢路径：rootActive=false 时若 Shizuku 可用则实时查一次；否则用缓存+boot_id 判断。 */
                boolean rootNow = false;
                boolean gotLive = false;
                if (rootActive) {
                    rootNow = true;
                    gotLive = true;
                }
                if (!gotLive && connected && granted) {
                    setUnlockProgress("正在检查临时 root 状态…");
                    final RootResult rr = queryRootShell();
                    if (rr.queried) {
                        gotLive = true;
                        rootNow = rr.active;
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                rootActive = rr.active;
                                rootInfo = rr.info;
                                saveRootState(rr.active, rr.info, rr.boot);
                                if (!executing) {
                                    render();
                                }
                            }
                        });
                    }
                }
                if (!gotLive) {
                    SharedPreferences p = prefs();
                    boolean cached = p.getBoolean("root_active", false);
                    String cb = p.getString("root_boot", "");
                    String cur = readBootId();
                    rootNow = cached && (cur == null || cur.equals(cb));
                }

                final boolean fRoot = rootNow;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        precheckRunning = false;
                        dismissUnlockProgress();
                        if (blUnlocked) {
                            showInfoDialog("提示", "当前 Bootloader 已经解锁");
                        } else if (!fRoot) {
                            showInfoDialog("提示", "当前无临时root权限，请先获取");
                        } else {
                            showRiskDialog(0);
                        }
                    }
                });
            }
        }).start();
    }

    /* ------------------------------------------------------------------ */
    /* 解锁 BL：5 个连续弹窗（强制阅读 2 秒 + 倒计时 + 红确认/绿取消）        */
    /* ------------------------------------------------------------------ */

    private void showRiskDialog(final int idx) {
        if (isFinishing()) {
            return;
        }
        final Dialog d = new Dialog(this);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setCancelable(false);
        d.setCanceledOnTouchOutside(false);

        final Handler h = new Handler(Looper.getMainLooper());

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(roundRect(C_CARD, 20, 0, 0));
        box.setPadding(dp(22), dp(22), dp(22), dp(18));

        TextView title = new TextView(this);
        title.setText(RISK_TITLES[idx]);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(C_TITLE);
        box.addView(title);

        TextView msg = new TextView(this);
        msg.setText(RISK_MESSAGES[idx]);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        msg.setTextColor(0xFF374151);
        msg.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.setMargins(0, dp(12), 0, 0);
        box.addView(msg, mlp);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.setMargins(0, dp(20), 0, 0);
        box.addView(btnRow, rlp);

        final Button cancel = new Button(this);
        cancel.setText("取消");
        cancel.setAllCaps(false);
        cancel.setTextColor(Color.WHITE);
        cancel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        cancel.setTypeface(Typeface.DEFAULT_BOLD);
        cancel.setBackground(roundRect(C_GREEN_BTN, 12, 0, 0));
        cancel.setMinWidth(0);
        cancel.setMinimumWidth(0);
        cancel.setMinHeight(0);
        cancel.setMinimumHeight(0);
        btnRow.addView(cancel, new LinearLayout.LayoutParams(0, dp(48), 1f));

        final Button confirm = new Button(this);
        confirm.setText("确认 (2s)");
        confirm.setAllCaps(false);
        confirm.setTextColor(Color.WHITE);
        confirm.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        confirm.setTypeface(Typeface.DEFAULT_BOLD);
        confirm.setBackground(roundRect(C_RED, 12, 0, 0));
        confirm.setEnabled(false);
        confirm.setAlpha(0.45f);
        confirm.setMinWidth(0);
        confirm.setMinimumWidth(0);
        confirm.setMinHeight(0);
        confirm.setMinimumHeight(0);
        LinearLayout.LayoutParams okp = new LinearLayout.LayoutParams(0, dp(48), 1f);
        okp.setMargins(dp(10), 0, 0, 0);
        btnRow.addView(confirm, okp);

        final Runnable enableRunnable = new Runnable() {
            @Override
            public void run() {
                if (d.isShowing()) {
                    confirm.setText("确认");
                    confirm.setEnabled(true);
                    confirm.setAlpha(1f);
                }
            }
        };
        final Runnable oneSecondRunnable = new Runnable() {
            @Override
            public void run() {
                if (d.isShowing()) {
                    confirm.setText("确认 (1s)");
                    h.postDelayed(enableRunnable, 1000);
                }
            }
        };
        d.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialog) {
                h.removeCallbacks(enableRunnable);
                h.removeCallbacks(oneSecondRunnable);
            }
        });

        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                h.removeCallbacks(enableRunnable);
                h.removeCallbacks(oneSecondRunnable);
                d.dismiss();
                Toast.makeText(MainActivity.this, "已取消解锁操作", Toast.LENGTH_SHORT).show();
            }
        });
        confirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!confirm.isEnabled()) {
                    return;
                }
                h.removeCallbacks(enableRunnable);
                h.removeCallbacks(oneSecondRunnable);
                d.dismiss();
                if (idx < 4) {
                    showRiskDialog(idx + 1);
                } else {
                    startUnlockFlow();
                }
            }
        });

        d.setContentView(box);
        d.show();
        Window w = d.getWindow();
        if (w != null) {
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            w.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        h.postDelayed(oneSecondRunnable, 1000);
    }

    private void showInfoDialog(final String titleText, final String msgText) {
        if (isFinishing()) {
            return;
        }
        final Dialog d = new Dialog(this);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setCancelable(true);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(roundRect(C_CARD, 20, 0, 0));
        box.setPadding(dp(22), dp(22), dp(22), dp(16));

        TextView title = new TextView(this);
        title.setText(titleText);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(C_TITLE);
        box.addView(title);

        TextView msg = new TextView(this);
        msg.setText(msgText);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        msg.setTextColor(0xFF374151);
        msg.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.setMargins(0, dp(12), 0, 0);
        box.addView(msg, mlp);

        Button ok = new Button(this);
        ok.setText("我知道了");
        ok.setAllCaps(false);
        ok.setTextColor(Color.WHITE);
        ok.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        ok.setTypeface(Typeface.DEFAULT_BOLD);
        ok.setBackground(roundRect(C_GREEN_BTN, 12, 0, 0));
        ok.setMinWidth(0);
        ok.setMinimumWidth(0);
        ok.setMinHeight(0);
        ok.setMinimumHeight(0);
        LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        olp.setMargins(0, dp(18), 0, 0);
        box.addView(ok, olp);
        ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    d.dismiss();
                } catch (Throwable t) {
                }
            }
        });

        d.setContentView(box);
        d.show();
        Window w = d.getWindow();
        if (w != null) {
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.88f);
            w.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private void showUnlockProgress(String msg) {
        showUnlockProgressInternal(null, msg);
    }

    /* 带标题的进度框（标题为 null 时保持当前标题不变） */
    private void showUnlockProgressTitled(String titleText, String msg) {
        showUnlockProgressInternal(titleText, msg);
    }

    private void showUnlockProgressInternal(String titleText, String msg) {
        if (isFinishing()) {
            return;
        }
        if (unlockProgressDialog == null) {
            Dialog d = new Dialog(this);
            d.requestWindowFeature(Window.FEATURE_NO_TITLE);
            d.setCancelable(false);
            d.setCanceledOnTouchOutside(false);
            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setGravity(Gravity.CENTER_HORIZONTAL);
            box.setBackground(roundRect(C_CARD, 20, 0, 0));
            box.setPadding(dp(24), dp(24), dp(24), dp(24));

            unlockProgressTitle = new TextView(this);
            unlockProgressTitle.setText("正在解锁 BL");
            unlockProgressTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
            unlockProgressTitle.setTypeface(Typeface.DEFAULT_BOLD);
            unlockProgressTitle.setTextColor(C_TITLE);
            unlockProgressTitle.setGravity(Gravity.CENTER);
            box.addView(unlockProgressTitle);

            ProgressBar pb = new ProgressBar(this);
            pb.setIndeterminate(true);
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(dp(36), dp(36));
            plp.setMargins(0, dp(16), 0, 0);
            box.addView(pb, plp);

            unlockProgressText = new TextView(this);
            unlockProgressText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            unlockProgressText.setTextColor(C_SUB);
            unlockProgressText.setGravity(Gravity.CENTER);
            unlockProgressText.setLineSpacing(dp(2), 1f);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.setMargins(0, dp(12), 0, 0);
            box.addView(unlockProgressText, tlp);

            d.setContentView(box);
            unlockProgressDialog = d;
        }
        if (titleText != null && unlockProgressTitle != null) {
            unlockProgressTitle.setText(titleText);
        }
        unlockProgressText.setText(msg);
        if (!unlockProgressDialog.isShowing()) {
            try {
                unlockProgressDialog.show();
                Window w = unlockProgressDialog.getWindow();
                if (w != null) {
                    int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.86f);
                    w.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
                }
            } catch (Throwable t) {
            }
        }
    }

    private void setUnlockProgress(final String msg) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                showUnlockProgress(msg);
            }
        });
    }

    private void dismissUnlockProgress() {
        try {
            if (unlockProgressDialog != null && unlockProgressDialog.isShowing()) {
                unlockProgressDialog.dismiss();
            }
        } catch (Throwable t) {
        }
    }

    private String prettyUnlockStatus(String st) {
        if (st == null) {
            return null;
        }
        if (st.contains("ALREADY_UNLOCKED")) {
            return "检测到设备已解锁，无需重复操作…";
        }
        if (st.contains("WIPE_TRIGGERED")) {
            return "devinfo 已写入，已触发清除数据，设备即将重启…";
        }
        if (st.contains("WIPING_DATA")) {
            return "devinfo 已写入，正在清除数据…";
        }
        if (st.contains("WRITTEN_OK") || st.contains("UNLOCK_WRITTEN")) {
            return "devinfo 已写入并校验通过…";
        }
        if (st.contains("ROOT_ACTIVE")) {
            return "已具备临时 root，准备写入 devinfo…";
        }
        int idx = st.indexOf("RUNNING attempt ");
        if (idx >= 0) {
            String rest = st.substring(idx + "RUNNING attempt ".length());
            int sp = rest.indexOf('/');
            if (sp > 0) {
                String n = rest.substring(0, sp);
                String tail = rest.substring(sp);
                int sp2 = tail.indexOf(' ');
                String mx = sp2 > 0 ? tail.substring(0, sp2) : "";
                return "正在获取临时 root（第 " + n + mx + " 轮尝试）\n请保持屏幕点亮，勿退出应用…";
            }
            return "正在获取临时 root（自动重试中）…";
        }
        if (st.contains("FAILED")) {
            return "尝试次数已用尽（FAILED）";
        }
        if (st.contains("ABORT_DEVICE")) {
            return "设备信息校验不通过，已中止";
        }
        return null;
    }

    private void startUnlockFlow() {
        if (unlockRunning || executing) {
            return;
        }
        boolean connected = false;
        try {
            connected = Shizuku.pingBinder();
        } catch (Throwable t) {
        }
        if (!connected) {
            showInfoDialog("Shizuku 未连接", "请先启动 Shizuku 服务并确认顶部显示“已连接”，再执行解锁 BL。");
            return;
        }
        unlockRunning = true;
        executing = true;
        runMessage = "正在解锁 BL…";
        showUnlockProgressTitled("正在解锁 BL", "正在校验设备信息…");
        render();
        new Thread(new Runnable() {
            @Override
            public void run() {
                doUnlock();
            }
        }).start();
    }

    private void finishUnlockFail(final String msg) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                unlockRunning = false;
                executing = false;
                dismissUnlockProgress();
                runMessage = msg;
                render();
                showInfoDialog("解锁未完成", msg);
            }
        });
    }

    private void finishUnlockAlready(final String msg) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                unlockRunning = false;
                executing = false;
                dismissUnlockProgress();
                runMessage = "";
                render();
                showInfoDialog("无需重复解锁", msg);
                refreshShizukuState();
                runRootCheckAsync();
            }
        });
    }

    private void doUnlock() {
        try {
            /* 1) Shizuku 授权 */
            boolean granted = false;
            try {
                granted = Shizuku.checkSelfPermission() == 0;
            } catch (Throwable t) {
            }
            if (!granted) {
                setUnlockProgress("需要 Shizuku 授权：请在弹窗中点击“始终允许”");
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            Shizuku.requestPermission(1);
                        } catch (Throwable t) {
                        }
                    }
                });
                for (int i = 0; i < 240; i++) {
                    Thread.sleep(500);
                    boolean ok = false;
                    try {
                        ok = Shizuku.pingBinder() && Shizuku.checkSelfPermission() == 0;
                    } catch (Throwable t) {
                    }
                    if (ok) {
                        granted = true;
                        break;
                    }
                }
            }
            if (!granted) {
                finishUnlockFail("未获得 Shizuku 授权，已取消解锁。");
                return;
            }


            /* 3) 启动解锁脚本（自动获取临时 root -> 写 devinfo -> 清数据重启） */
            setUnlockProgress("正在执行解锁流程（自动重试，请保持屏幕点亮）…");
            final String libdir = getApplicationInfo().nativeLibraryDir;
            final ShizukuRemoteProcess p = newProcess(new String[]{
                    "/system/bin/sh", libdir + "/libunlock_script.so", libdir, "/data/local/tmp", "200"});
            final AtomicBoolean done = new AtomicBoolean(false);
            Thread poller = new Thread(new Runnable() {
                @Override
                public void run() {
                    while (!done.get()) {
                        try {
                            Thread.sleep(2000);
                        } catch (InterruptedException e) {
                            break;
                        }
                        if (done.get()) {
                            break;
                        }
                        String st = runShell("tail -n 1 /sdcard/UAR_UNLOCK_STATUS.txt 2>/dev/null; echo; cat /data/local/tmp/uar_unlock_result 2>/dev/null");
                        String pretty = prettyUnlockStatus(st);
                        if (pretty != null) {
                            setUnlockProgress(pretty);
                        }
                    }
                }
            });
            poller.setDaemon(true);
            poller.start();
            final int code = p.waitFor();
            done.set(true);
            Thread.sleep(300);

            /* 4) 读取 stage 结果 */
            String res = runShell("cat /data/local/tmp/uar_unlock_result 2>/dev/null");
            String r = res == null ? "" : res.trim();
            if (r.contains("ALREADY_UNLOCKED")) {
                finishUnlockAlready("检测到设备已处于解锁状态（devinfo 已是 01 01），\n本次未修改任何分区、未清除数据。");
                return;
            }
            if (r.contains("WRITTEN_OK") || r.contains("WIPING_DATA") || r.contains("WIPE_TRIGGERED")) {
                setUnlockProgress("devinfo 已写入，正在清除数据并重启…");
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(MainActivity.this, "解锁成功，设备即将清除数据并重启", Toast.LENGTH_LONG).show();
                    }
                });
                // 等待设备重启；若长时间仍在线则兜底触发重启
                for (int i = 0; i < 10; i++) {
                    Thread.sleep(2000);
                    try {
                        if (!Shizuku.pingBinder()) {
                            break;
                        }
                    } catch (Throwable t) {
                        break;
                    }
                }
                try {
                    runShell("/system/bin/reboot");
                } catch (Throwable t) {
                }
                return;
            }
            String detail = r.length() > 0 ? r : ("exit=" + code);
            finishUnlockFail("解锁失败（" + detail + "），devinfo 未写入或校验未通过，可重试。");
        } catch (final Throwable t) {
            finishUnlockFail("解锁过程出错：" + t);
        }
    }

    /* ------------------------------------------------------------------ */
    /* 回锁 BL（仅内测 INTERNAL_BUILD 可见，高风险）                        */
    /* ------------------------------------------------------------------ */

    private void showRelockWarning() {
        if (isFinishing()) {
            return;
        }
        final Dialog d = new Dialog(this);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setCancelable(false);
        d.setCanceledOnTouchOutside(false);
        final Handler h = new Handler(Looper.getMainLooper());

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(roundRect(C_CARD, 20, 0, 0));
        box.setPadding(dp(22), dp(22), dp(22), dp(18));

        TextView title = new TextView(this);
        title.setText("⚠ 回锁 BL · 内测高风险功能");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(C_RED_DARK);
        box.addView(title);

        TextView msg = new TextView(this);
        msg.setText("本功能把 devinfo 从解锁态（01 01）写回原厂锁定态（00 00），随后清空全部数据并重启。\n\n"
                + "• 仅在本内测版本提供；对外发布版不含此选项。\n"
                + "• 回锁后若数据未清干净，开机可能出现「设备已损坏」提示，需在手机上手动选择「清除全部数据」（切勿选「修复系统」）。\n"
                + "• 回锁后无法再直接使用 Magisk 持久 root，如需重新解锁请再次走解锁流程。\n"
                + "• 操作不可逆，可能导致设备无法开机或数据永久丢失，请自行评估风险并自行承担全部后果。");
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        msg.setTextColor(0xFF374151);
        msg.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.setMargins(0, dp(12), 0, 0);
        box.addView(msg, mlp);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.setMargins(0, dp(20), 0, 0);
        box.addView(btnRow, rlp);

        final Button cancel = new Button(this);
        cancel.setText("取消");
        cancel.setAllCaps(false);
        cancel.setTextColor(Color.WHITE);
        cancel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        cancel.setTypeface(Typeface.DEFAULT_BOLD);
        cancel.setBackground(roundRect(C_GREEN_BTN, 12, 0, 0));
        cancel.setMinWidth(0);
        cancel.setMinimumWidth(0);
        cancel.setMinHeight(0);
        cancel.setMinimumHeight(0);
        btnRow.addView(cancel, new LinearLayout.LayoutParams(0, dp(48), 1f));

        final Button confirm = new Button(this);
        confirm.setText("确认回锁 (2s)");
        confirm.setAllCaps(false);
        confirm.setTextColor(Color.WHITE);
        confirm.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        confirm.setTypeface(Typeface.DEFAULT_BOLD);
        confirm.setBackground(roundRect(C_RED, 12, 0, 0));
        confirm.setEnabled(false);
        confirm.setAlpha(0.45f);
        confirm.setMinWidth(0);
        confirm.setMinimumWidth(0);
        confirm.setMinHeight(0);
        confirm.setMinimumHeight(0);
        LinearLayout.LayoutParams okp = new LinearLayout.LayoutParams(0, dp(48), 1f);
        okp.setMargins(dp(10), 0, 0, 0);
        btnRow.addView(confirm, okp);

        final Runnable enableRunnable = new Runnable() {
            @Override public void run() {
                if (d.isShowing()) {
                    confirm.setText("确认回锁");
                    confirm.setEnabled(true);
                    confirm.setAlpha(1f);
                }
            }
        };
        final Runnable oneSecondRunnable = new Runnable() {
            @Override public void run() {
                if (d.isShowing()) {
                    confirm.setText("确认回锁 (1s)");
                    h.postDelayed(enableRunnable, 1000);
                }
            }
        };
        d.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override public void onDismiss(DialogInterface dialog) {
                h.removeCallbacks(enableRunnable);
                h.removeCallbacks(oneSecondRunnable);
            }
        });
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                h.removeCallbacks(enableRunnable);
                h.removeCallbacks(oneSecondRunnable);
                d.dismiss();
                Toast.makeText(MainActivity.this, "已取消回锁操作", Toast.LENGTH_SHORT).show();
            }
        });
        confirm.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (!confirm.isEnabled()) {
                    return;
                }
                h.removeCallbacks(enableRunnable);
                h.removeCallbacks(oneSecondRunnable);
                d.dismiss();
                checkRelockRoot();
            }
        });

        d.setContentView(box);
        d.show();
        Window w = d.getWindow();
        if (w != null) {
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            w.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        h.postDelayed(oneSecondRunnable, 1000);
    }

    /* 回锁前置：必须先有临时 root（兼容 GhostLock/GPU/UAR 三种桥接，接口统一为 uar_rootme）。
     * 无 root 时不自动获取，改为弹窗提示用户先获取临时 root。
     * 注意：queryRootShell() 需起 shell 进程，必须在后台线程执行，避免卡住 UI。 */
    private void checkRelockRoot() {
        /* 立即反馈，避免点击后无响应感 */
        showUnlockProgressTitled("正在检查", "正在检查临时 root 状态，请稍候…");
        new Thread(new Runnable() {
            @Override
            public void run() {
                boolean connected = false;
                try {
                    connected = Shizuku.pingBinder();
                } catch (Throwable t) {
                }
                boolean granted = false;
                if (connected) {
                    try {
                        granted = Shizuku.checkSelfPermission() == 0;
                    } catch (Throwable t) {
                    }
                }
                if (!connected || !granted) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            dismissUnlockProgress();
                            boolean c2 = false;
                            try { c2 = Shizuku.pingBinder(); } catch (Throwable t) { }
                            if (!c2) {
                                showInfoDialog("Shizuku 未连接", "请先启动 Shizuku 服务并确认顶部显示“已连接”，获取临时 root 后再执行回锁 BL。");
                            } else {
                                showInfoDialog("需要 Shizuku 授权", "请先在弹窗中点击“始终允许”授权 Shizuku，获取临时 root 后再执行回锁 BL。");
                            }
                        }
                    });
                    return;
                }
                boolean rootNow = false;
                if (rootActive) {
                    rootNow = true;
                } else {
                    final RootResult rr = queryRootShell();
                    if (rr.queried) {
                        rootNow = rr.active;
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                rootActive = rr.active;
                                rootInfo = rr.info;
                                saveRootState(rr.active, rr.info, rr.boot);
                                if (!executing) {
                                    render();
                                }
                            }
                        });
                    } else {
                        SharedPreferences p = prefs();
                        boolean cached = p.getBoolean("root_active", false);
                        String cb = p.getString("root_boot", "");
                        String cur = readBootId();
                        rootNow = cached && (cur == null || cur.equals(cb));
                    }
                }
                final boolean fRoot = rootNow;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        dismissUnlockProgress();
                        if (fRoot) {
                            startRelockFlow();
                        } else {
                            showInfoDialog("当前无临时 root 权限",
                                    "回锁 BL 需要先获取临时 root（支持 GhostLock / GPU / UAR 三种方案，任意一种均可）。\n\n"
                                    + "请先在首页点击“一键执行”获取临时 root，确认顶部显示“已有 root 权限”后，再进入菜单执行回锁 BL。\n\n"
                                    + "本功能不会自动获取 root。");
                        }
                    }
                });
            }
        }).start();
    }

    private void startRelockFlow() {
        boolean connected = false;
        try {
            connected = Shizuku.pingBinder();
        } catch (Throwable t) {
        }
        if (!connected) {
            showInfoDialog("Shizuku 未连接", "请先启动 Shizuku 服务并确认顶部显示“已连接”，再执行回锁 BL。");
            return;
        }
        unlockRunning = true;
        executing = true;
        runMessage = "正在回锁 BL…";
        showUnlockProgressTitled("正在回锁 BL", "正在准备回锁…");
        render();
        new Thread(new Runnable() {
            @Override public void run() {
                doRelock();
            }
        }).start();
    }

    private void doRelock() {
        try {
            boolean granted = false;
            try {
                granted = Shizuku.checkSelfPermission() == 0;
            } catch (Throwable t) {
            }
            if (!granted) {
                setUnlockProgress("需要 Shizuku 授权：请在弹窗中点击“始终允许”");
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        try { Shizuku.requestPermission(1); } catch (Throwable t) { }
                    }
                });
                for (int i = 0; i < 240; i++) {
                    Thread.sleep(500);
                    boolean ok = false;
                    try {
                        ok = Shizuku.pingBinder() && Shizuku.checkSelfPermission() == 0;
                    } catch (Throwable t) {
                    }
                    if (ok) { granted = true; break; }
                }
            }
            if (!granted) {
                finishUnlockFail("未获得 Shizuku 授权，已取消回锁。");
                return;
            }

            setUnlockProgress("正在执行回锁流程（自动获取临时 root，请保持屏幕点亮）…");
            final String libdir = getApplicationInfo().nativeLibraryDir;
            final ShizukuRemoteProcess p = newProcess(new String[]{
                    "/system/bin/sh", libdir + "/librelock_script.so", libdir, "/data/local/tmp", "200"});
            final AtomicBoolean done = new AtomicBoolean(false);
            Thread poller = new Thread(new Runnable() {
                @Override public void run() {
                    while (!done.get()) {
                        try { Thread.sleep(2000); } catch (InterruptedException e) { break; }
                        if (done.get()) break;
                        String st = runShell("tail -n 1 /sdcard/UAR_RELOCK_STATUS.txt 2>/dev/null; echo; cat /data/local/tmp/uar_relock_result 2>/dev/null");
                        String pretty = prettyRelockStatus(st);
                        if (pretty != null) setUnlockProgress(pretty);
                    }
                }
            });
            poller.setDaemon(true);
            poller.start();
            final int code = p.waitFor();
            done.set(true);
            Thread.sleep(300);

            String res = runShell("cat /data/local/tmp/uar_relock_result 2>/dev/null");
            String r = res == null ? "" : res.trim();
            if (r.contains("ALREADY_LOCKED")) {
                finishUnlockFail("设备当前已是锁定态（devinfo 00 00），无需回锁，未修改任何分区。");
                return;
            }
            if (r.contains("WRITTEN_OK") || r.contains("WIPING_DATA") || r.contains("WIPE_TRIGGERED")) {
                setUnlockProgress("devinfo 已回写，正在清除数据并重启…");
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        Toast.makeText(MainActivity.this, "回锁成功，设备即将清除数据并重启", Toast.LENGTH_LONG).show();
                    }
                });
                for (int i = 0; i < 10; i++) {
                    Thread.sleep(2000);
                    try {
                        if (!Shizuku.pingBinder()) break;
                    } catch (Throwable t) { break; }
                }
                try { runShell("/system/bin/reboot"); } catch (Throwable t) { }
                return;
            }
            String detail = r.length() > 0 ? r : ("exit=" + code);
            finishUnlockFail("回锁失败（" + detail + "），devinfo 未写回，可重试。");
        } catch (final Throwable t) {
            finishUnlockFail("回锁过程出错：" + t);
        }
    }

    private String prettyRelockStatus(String st) {
        if (st == null) return null;
        if (st.contains("ROOT_ACTIVE")) return "已获取临时 root，正在写回 devinfo…";
        if (st.contains("RUNNING")) return "正在获取临时 root（自动重试）…";
        if (st.contains("WIPING_DATA")) return "devinfo 已回写，正在清除数据…";
        if (st.contains("WIPE_TRIGGERED")) return "数据清除已触发，即将重启…";
        if (st.contains("WRITTEN_OK")) return "devinfo 已回写，准备清除数据…";
        return null;
    }

    /* ------------------------------------------------------------------ */
    /* 渲染                                                                */
    /* ------------------------------------------------------------------ */

    private void render() {
        boolean ghostSelected = METHOD_GHOST.equals(selectedMethod);
        boolean gpuSelected = METHOD_GPU.equals(selectedMethod);
        boolean uarSelected = METHOD_UAR.equals(selectedMethod);
        if (rootActive) {
            rootPanel.setBackground(roundRect(C_GREEN_BG, 20, 1, C_GREEN_STROKE));
            tvRootTitle.setText("✓ 已有 root 权限");
            tvRootTitle.setTextColor(C_GREEN);
            StringBuilder sb = new StringBuilder();
            if (rootInfo != null && rootInfo.length() > 0) {
                sb.append(rootInfo).append('\n');
            }
            sb.append("临时 root 已生效，重启后失效");
            tvRootSub.setText(sb.toString());
            tvRootSub.setTextColor(C_GREEN_DARK);
            tvMethodHeader.setVisibility(View.GONE);
            methodSelector.setVisibility(View.GONE);
            btnExecute.setVisibility(View.GONE);
            progress.setVisibility(View.GONE);
            tvRunStatus.setVisibility(View.GONE);
            tvRunStatus.setText("");
            tvRootHint.setVisibility(View.GONE);
        } else {
            rootPanel.setBackground(roundRect(C_CARD, 20, 1, C_STROKE));
            tvRootTitle.setText("当前无 root 权限");
            tvRootTitle.setTextColor(C_TITLE);
            tvRootSub.setText("选择下方临时 root 方案，再点击按钮一键获取");
            tvRootSub.setTextColor(C_SUB);

            boolean locked = executing || unlockRunning;
            tvMethodHeader.setVisibility(View.VISIBLE);
            methodSelector.setVisibility(View.VISIBLE);
            methodSelector.setAlpha(locked ? 0.55f : 1f);
            cardGhost.setEnabled(!locked);
            cardGpu.setEnabled(!locked);
            cardUar.setEnabled(!locked);
            styleMethodCard(cardGhost, tvGhostTitle, ghostSelected);
            styleMethodCard(cardGpu, tvGpuTitle, gpuSelected);
            styleUarCard(cardUar, tvUarTitle, uarSelected);
            if (tvGhostTitle != null) {
                tvGhostTitle.setText(ghostSelected ? "✓ " + GHOST_TITLE : GHOST_TITLE);
            }
            if (tvGpuTitle != null) {
                tvGpuTitle.setText(gpuSelected ? "✓ " + GPU_TITLE : GPU_TITLE);
            }
            if (tvUarTitle != null) {
                tvUarTitle.setText(buildUarTitle(uarSelected));
            }

            btnExecute.setVisibility(View.VISIBLE);
            btnExecute.setEnabled(!locked);
            btnExecute.setAlpha(executing ? 0.55f : 1f);
            btnExecute.setText(executing ? "正在执行…" : "一键执行");
            progress.setVisibility(executing ? View.VISIBLE : View.GONE);
            if (executing || (runMessage != null && runMessage.length() > 0)) {
                tvRunStatus.setVisibility(View.VISIBLE);
                tvRunStatus.setText(runMessage == null ? "" : runMessage);
            } else {
                tvRunStatus.setVisibility(View.GONE);
                tvRunStatus.setText("");
            }
            tvRootHint.setText(uarSelected ? ROOT_HINT_UAR : (ghostSelected ? ROOT_HINT_GHOST : ROOT_HINT_GPU));
            tvRootHint.setVisibility(executing ? View.GONE : View.VISIBLE);
        }
    }
}
