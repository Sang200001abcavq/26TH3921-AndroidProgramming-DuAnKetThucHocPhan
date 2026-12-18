package till.edu.quanlyphongtro;

import android.database.Cursor;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    private EditText electricPrice, waterPrice, trashFee, internetFee, collectionDay;
    private LinearLayout content;
    private TroDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        database = new TroDatabase(this);
        database.seedReportSample();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF5F5F5);
        setContentView(root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(0, bars.top, 0, bars.bottom);
            return insets;
        });

        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setBackgroundColor(0xFFFFFFFF);
        Button menuButton = new Button(this);
        menuButton.setText("☰");
        menuButton.setTextSize(24);
        menuButton.setContentDescription("Mở menu");
        toolbar.addView(menuButton, new LinearLayout.LayoutParams(dp(56), dp(56)));
        TextView toolbarTitle = new TextView(this);
        toolbarTitle.setText("Quản lý nhà trọ");
        toolbarTitle.setTextSize(20);
        toolbarTitle.setTextColor(0xFF172554);
        toolbar.addView(toolbarTitle);
        root.addView(toolbar);
        menuButton.setOnClickListener(v -> showNavigationMenu(menuButton));

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(12), dp(20), dp(12));
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        showHome();
    }

    private void showNavigationMenu(android.view.View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add("Trang chủ").setOnMenuItemClickListener(item -> { showHome(); return true; });
        menu.getMenu().add("Quản lý phòng").setOnMenuItemClickListener(item -> { showRooms(); return true; });
        menu.getMenu().add("Người thuê").setOnMenuItemClickListener(item -> { showTenants(); return true; });
        menu.getMenu().add("Hóa đơn").setOnMenuItemClickListener(item -> { showInvoices(); return true; });
        menu.getMenu().add("Thống kê").setOnMenuItemClickListener(item -> { showStatistics(); return true; });
        menu.getMenu().add("Nhắc việc").setOnMenuItemClickListener(item -> { showReminders(); return true; });
        menu.getMenu().add("Giá dịch vụ").setOnMenuItemClickListener(item -> { showSettings(); return true; });
        menu.show();
    }

    private void showHome() {
        content.removeAllViews();
        addTitle("Quản lý nhà trọ");
        java.util.Calendar now = java.util.Calendar.getInstance();
        Cursor summary = database.summary(now.get(java.util.Calendar.MONTH) + 1,
                now.get(java.util.Calendar.YEAR));
        if (summary.moveToFirst()) {
            addDashboardGrid(summary.getInt(0), summary.getInt(1), summary.getLong(3), summary.getLong(2));
        }
        summary.close();
        addDashboardGridButton("Phòng", "Quản lý phòng", this::showRooms,
                "Người thuê", "Quản lý người thuê", this::showTenants);
        addDashboardGridButton("Hóa đơn", "Lập hóa đơn", this::showInvoices,
                "Lịch sử", "Xem hóa đơn đã lưu", this::showInvoices);
        addDashboardGridButton("Thống kê", "Doanh thu và công nợ", this::showStatistics,
                "Cài đặt giá", "Đơn giá dịch vụ", this::showSettings);
    }

    private void addDashboardGrid(int roomCount, int vacantCount, long unpaid, long revenue) {
        addDashboardGridButton("Tổng số phòng", String.valueOf(roomCount), null,
                "Phòng trống", String.valueOf(vacantCount), null);
        addDashboardGridButton("Chưa thu tiền", formatMoney(unpaid), null,
                "Doanh thu tháng", formatMoney(revenue), null);
    }

    private void addDashboardGridButton(String leftTitle, String leftSubtitle, Runnable leftAction,
                                        String rightTitle, String rightSubtitle, Runnable rightAction) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        addDashboardCell(row, leftTitle, leftSubtitle, leftAction);
        addDashboardCell(row, rightTitle, rightSubtitle, rightAction);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(8);
        content.addView(row, params);
    }

    private void addDashboardCell(LinearLayout row, String title, String subtitle, Runnable action) {
        Button cell = new Button(this);
        cell.setText(title + "\n" + subtitle);
        cell.setAllCaps(false);
        cell.setMinHeight(dp(78));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        params.setMargins(dp(4), 0, dp(4), 0);
        row.addView(cell, params);
        if (action == null) cell.setEnabled(false);
        else cell.setOnClickListener(v -> action.run());
    }

    private void addMenuButton(String title, String description, Runnable action) {
        Button button = new Button(this);
        button.setText(title + "\n" + description);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER_VERTICAL);
        button.setMinHeight(dp(72));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(8);
        content.addView(button, params);
        button.setOnClickListener(v -> action.run());
    }

    private void showReminders() {
        content.removeAllViews();
        addTitle("Nhắc việc");
        int collectionDay = getPreferences(MODE_PRIVATE).getInt("collection_day", 5);
        java.util.Calendar today = java.util.Calendar.getInstance();
        addMessage("Ngày nhắc thu tiền hằng tháng: " + collectionDay);
        Cursor bills = database.invoices();
        boolean unpaid = false;
        while (bills.moveToNext()) {
            if (bills.getInt(7) == 0) {
                unpaid = true;
                addMessage("Chưa thu: " + bills.getString(1) + ", kỳ "
                        + bills.getInt(2) + "/" + bills.getInt(3) + " — "
                        + formatMoney(bills.getLong(6)));
            }
        }
        bills.close();
        if (!unpaid) addMessage("Không có hóa đơn chưa thu.");
        Cursor tenantCursor = database.tenants();
        java.text.SimpleDateFormat format = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
        java.util.Calendar limit = (java.util.Calendar) today.clone();
        limit.add(java.util.Calendar.DAY_OF_YEAR, 10);
        String todayText = format.format(today.getTime());
        String limitText = format.format(limit.getTime());
        boolean contractAlert = false;
        while (tenantCursor.moveToNext()) {
            String end = tenantCursor.getString(4);
            if (end != null && end.compareTo(todayText) >= 0 && end.compareTo(limitText) <= 0) {
                contractAlert = true;
                addMessage("Hợp đồng sắp hết hạn: " + tenantCursor.getString(0)
                        + " (" + tenantCursor.getString(2) + "), ngày " + end);
            }
        }
        tenantCursor.close();
        if (!contractAlert) addMessage("Không có hợp đồng hết hạn trong 10 ngày tới.");
        addMessage("Nhắc đăng ký cư trú chưa khả dụng vì hồ sơ người thuê chưa có trạng thái cư trú.");
    }

    private void showStatistics() {
        content.removeAllViews();
        java.util.Calendar now = java.util.Calendar.getInstance();
        int month = now.get(java.util.Calendar.MONTH) + 1;
        int year = now.get(java.util.Calendar.YEAR);
        addTitle("Thống kê");
        addMessage("Doanh thu đã thu trong tháng " + month + "/" + year
                + " được tính theo các hóa đơn đã đánh dấu đã thu.");
        Cursor summary = database.summary(month, year);
        if (summary.moveToFirst()) {
            addStat("Tổng số phòng", String.valueOf(summary.getInt(0)));
            addStat("Phòng còn trống", String.valueOf(summary.getInt(1)));
            addStat("Doanh thu tháng này", formatMoney(summary.getLong(2)));
            addStat("Tổng tiền chưa thu", formatMoney(summary.getLong(3)));
        }
        summary.close();
        Button invoices = new Button(this);
        invoices.setText("Mở hóa đơn");
        content.addView(invoices);
        invoices.setOnClickListener(v -> showInvoices());
    }

    private void addStat(String label, String value) {
        TextView item = new TextView(this);
        item.setText(label + "\n" + value);
        item.setTextSize(18);
        item.setTextColor(0xFF172554);
        item.setPadding(dp(16), dp(14), dp(16), dp(14));
        item.setBackgroundColor(0xFFFFFFFF);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(8);
        content.addView(item, params);
    }

    private String formatMoney(long value) {
        return String.format(java.util.Locale.getDefault(), "%,d đ", value);
    }

    private void showRooms() {
        content.removeAllViews();
        addTitle("Quản lý phòng");
        Button add = new Button(this);
        add.setText("Thêm phòng");
        content.addView(add);
        add.setOnClickListener(v -> showAddRoom());

        Cursor cursor = database.rooms();
        boolean hasRooms = false;
        while (cursor.moveToNext()) {
            hasRooms = true;
            TextView row = new TextView(this);
            row.setText(cursor.getString(1) + " — " + String.format(java.util.Locale.getDefault(), "%,d", cursor.getLong(2))
                    + " đ\n" + (cursor.getInt(4) == 1 ? "Đang thuê" : "Còn trống")
                    + (cursor.getString(3) == null || cursor.getString(3).isEmpty() ? "" : "\n" + cursor.getString(3)));
            row.setTextSize(16);
            row.setTextColor(0xFF222222);
            row.setPadding(dp(16), dp(14), dp(16), dp(14));
            row.setBackgroundColor(0xFFFFFFFF);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.topMargin = dp(8);
            content.addView(row, params);
        }
        cursor.close();
        if (!hasRooms) addMessage("Chưa có phòng. Nhấn “Thêm phòng” để bắt đầu.");
    }

    private void showInvoices() {
        content.removeAllViews();
        addTitle("Hóa đơn và thu tiền");
        Button create = new Button(this);
        create.setText("Lập hóa đơn tháng");
        content.addView(create);
        create.setOnClickListener(v -> showCreateInvoice());

        Cursor cursor = database.invoices();
        boolean found = false;
        while (cursor.moveToNext()) {
            found = true;
            long invoiceId = cursor.getLong(0);
            TextView row = new TextView(this);
            row.setText(cursor.getString(1) + " — " + cursor.getInt(2) + "/" + cursor.getInt(3)
                    + "\nĐiện: " + cursor.getLong(4) + " kWh, nước: " + cursor.getLong(5) + " m³"
                    + "\nTổng: " + String.format(java.util.Locale.getDefault(), "%,d", cursor.getLong(6)) + " đ"
                    + "\nTrạng thái: " + (cursor.getInt(7) == 1 ? "Đã thu" : "Chưa thu"));
            row.setTextSize(16);
            row.setPadding(dp(16), dp(14), dp(16), dp(14));
            row.setBackgroundColor(0xFFFFFFFF);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.topMargin = dp(8);
            content.addView(row, params);
            Button share = new Button(this);
            share.setText("Chia sẻ hóa đơn");
            content.addView(share);
            String shareText = "HÓA ĐƠN TIỀN PHÒNG\nPhòng: " + cursor.getString(1)
                    + "\nKỳ: " + cursor.getInt(2) + "/" + cursor.getInt(3)
                    + "\nĐiện: " + cursor.getLong(4) + " kWh"
                    + "\nNước: " + cursor.getLong(5) + " m³"
                    + "\nTổng tiền: " + String.format(java.util.Locale.getDefault(), "%,d", cursor.getLong(6)) + " đ";
            share.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.putExtra(android.content.Intent.EXTRA_TEXT, shareText);
                startActivity(android.content.Intent.createChooser(intent, "Chia sẻ hóa đơn"));
            });
            if (cursor.getInt(7) == 0) {
                Button paid = new Button(this);
                paid.setText("Đánh dấu đã thu");
                content.addView(paid);
                paid.setOnClickListener(v -> {
                    database.markInvoicePaid(invoiceId);
                    showInvoices();
                });
            }
        }
        cursor.close();
        if (!found) addMessage("Chưa có hóa đơn.");
    }

    private void showCreateInvoice() {
        Cursor roomCursor = database.invoiceRooms();
        java.util.ArrayList<Long> roomIds = new java.util.ArrayList<>();
        java.util.ArrayList<Long> rents = new java.util.ArrayList<>();
        java.util.ArrayList<String> roomNames = new java.util.ArrayList<>();
        while (roomCursor.moveToNext()) {
            roomIds.add(roomCursor.getLong(0));
            roomNames.add(roomCursor.getString(1));
            rents.add(roomCursor.getLong(2));
        }
        roomCursor.close();
        if (roomIds.isEmpty()) {
            Toast.makeText(this, "Hãy thêm phòng trước khi lập hóa đơn.", Toast.LENGTH_SHORT).show();
            return;
        }
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(8), dp(20), 0);
        Spinner room = new Spinner(this);
        room.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, roomNames));
        form.addView(room);
        java.util.Calendar today = java.util.Calendar.getInstance();
        EditText month = numericField("Tháng (1–12)", String.valueOf(today.get(java.util.Calendar.MONTH) + 1));
        form.addView(month);
        EditText year = numericField("Năm", String.valueOf(today.get(java.util.Calendar.YEAR)));
        form.addView(year);
        EditText electricity = numericField("Điện tiêu thụ (kWh)", "");
        form.addView(electricity);
        EditText water = numericField("Nước tiêu thụ (m³)", "");
        form.addView(water);

        new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Lập hóa đơn").setView(form)
                .setPositiveButton("Tính và lưu", (dialog, which) -> {
                    try {
                        int invoiceMonth = Integer.parseInt(month.getText().toString().trim());
                        int invoiceYear = Integer.parseInt(year.getText().toString().trim());
                        long electricUse = Long.parseLong(electricity.getText().toString().trim());
                        long waterUse = Long.parseLong(water.getText().toString().trim());
                        if (invoiceMonth < 1 || invoiceMonth > 12 || invoiceYear < 2000 || electricUse < 0 || waterUse < 0) {
                            Toast.makeText(this, "Kiểm tra tháng, năm và chỉ số tiêu thụ.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        android.content.SharedPreferences prefs = getPreferences(MODE_PRIVATE);
                        long total = rents.get(room.getSelectedItemPosition())
                                + electricUse * prefs.getInt("electric", 3500)
                                + waterUse * prefs.getInt("water", 15000)
                                + prefs.getInt("trash", 20000) + prefs.getInt("internet", 50000);
                        long result = database.addInvoice(roomIds.get(room.getSelectedItemPosition()),
                                invoiceMonth, invoiceYear, electricUse, waterUse, total);
                        if (result == -1) {
                            Toast.makeText(this, "Hóa đơn phòng này trong tháng đã tồn tại.", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Đã lưu hóa đơn: "
                                    + String.format(java.util.Locale.getDefault(), "%,d", total) + " đ", Toast.LENGTH_SHORT).show();
                            showInvoices();
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Nhập đầy đủ tháng, năm và mức tiêu thụ hợp lệ.", Toast.LENGTH_SHORT).show();
                    }
                }).setNegativeButton("Hủy", null).show();
    }

    private EditText numericField(String hint, String value) {
        EditText field = new EditText(this);
        field.setHint(hint);
        field.setInputType(InputType.TYPE_CLASS_NUMBER);
        field.setText(value);
        return field;
    }

    private void showTenants() {
        content.removeAllViews();
        addTitle("Quản lý người thuê");
        Button add = new Button(this);
        add.setText("Thêm người thuê");
        content.addView(add);
        add.setOnClickListener(v -> showAddTenant());
        Cursor cursor = database.tenants();
        boolean found = false;
        while (cursor.moveToNext()) {
            found = true;
            TextView row = new TextView(this);
            row.setText(cursor.getString(0) + "\n" + cursor.getString(2)
                    + "\nĐiện thoại: " + (cursor.getString(1) == null ? "" : cursor.getString(1))
                    + "\nHợp đồng đến: " + cursor.getString(4)
                    + "\nTrạng thái thuê: " + (cursor.getInt(6) == 1 ? "Đang thuê" : "Đã trả phòng")
                    + "\nCư trú: " + (cursor.getInt(7) == 1 ? "Đã đăng ký" : "Chưa đăng ký"));
            row.setTextSize(16);
            row.setPadding(dp(16), dp(14), dp(16), dp(14));
            row.setBackgroundColor(0xFFFFFFFF);
            content.addView(row);
        }
        cursor.close();
        if (!found) addMessage("Chưa có người thuê.");
    }

    private void showAddTenant() {
        Cursor rooms = database.availableRooms();
        java.util.ArrayList<Long> roomIds = new java.util.ArrayList<>();
        java.util.ArrayList<String> roomNames = new java.util.ArrayList<>();
        while (rooms.moveToNext()) {
            roomIds.add(rooms.getLong(0));
            roomNames.add(rooms.getString(1));
        }
        rooms.close();
        if (roomIds.isEmpty()) {
            Toast.makeText(this, "Hãy thêm phòng còn trống trước.", Toast.LENGTH_SHORT).show();
            return;
        }
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(8), dp(20), 0);
        EditText name = textField("Họ tên người thuê");
        form.addView(name);
        EditText phone = textField("Số điện thoại");
        phone.setInputType(InputType.TYPE_CLASS_PHONE);
        form.addView(phone);
        Spinner room = new Spinner(this);
        room.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, roomNames));
        form.addView(room);
        EditText moveIn = textField("Ngày vào ở (yyyy-MM-dd)");
        form.addView(moveIn);
        EditText contractEnd = textField("Ngày hết hạn hợp đồng (yyyy-MM-dd)");
        form.addView(contractEnd);
        EditText deposit = new EditText(this);
        deposit.setHint("Tiền đặt cọc");
        deposit.setInputType(InputType.TYPE_CLASS_NUMBER);
        form.addView(deposit);
        new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Thêm người thuê").setView(form)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String tenantName = name.getText().toString().trim();
                    String startDate = moveIn.getText().toString().trim();
                    String endDate = contractEnd.getText().toString().trim();
                    if (tenantName.isEmpty() || !startDate.matches("\\d{4}-\\d{2}-\\d{2}")
                            || !endDate.matches("\\d{4}-\\d{2}-\\d{2}") || endDate.compareTo(startDate) < 0) {
                        Toast.makeText(this, "Nhập họ tên và ngày hợp đồng đúng dạng yyyy-MM-dd.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        long amount = deposit.getText().length() == 0 ? 0 : Long.parseLong(deposit.getText().toString());
                        if (amount < 0 || database.addTenant(tenantName, phone.getText().toString().trim(),
                                roomIds.get(room.getSelectedItemPosition()), startDate, endDate, amount) == -1) {
                            Toast.makeText(this, "Không lưu được người thuê hoặc tiền cọc không hợp lệ.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        Toast.makeText(this, "Đã thêm người thuê", Toast.LENGTH_SHORT).show();
                        showTenants();
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Tiền cọc không hợp lệ.", Toast.LENGTH_SHORT).show();
                    }
                }).setNegativeButton("Hủy", null).show();
    }

    private EditText textField(String hint) {
        EditText field = new EditText(this);
        field.setHint(hint);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | InputType.TYPE_TEXT_FLAG_AUTO_CORRECT);
        return field;
    }

    private void showSettings() {
        content.removeAllViews();
        addTitle("Cài đặt giá dịch vụ");
        electricPrice = addField("Đơn giá điện (đồng/kWh)", "electric", 3500);
        waterPrice = addField("Đơn giá nước (đồng/m³)", "water", 15000);
        trashFee = addField("Phí rác mỗi tháng (đồng)", "trash", 20000);
        internetFee = addField("Phí internet mỗi tháng (đồng)", "internet", 50000);
        collectionDay = addField("Ngày nhắc thu tiền (1–28)", "collection_day", 5);
        Button save = new Button(this);
        save.setText("Lưu cài đặt");
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(20);
        content.addView(save, params);
        save.setOnClickListener(v -> saveSettings());
    }

    private void addTitle(String text) {
        TextView title = new TextView(this);
        title.setText(text);
        title.setTextSize(24);
        title.setTextColor(0xFF172554);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(12), 0, dp(16));
        content.addView(title);
    }

    private void addMessage(String text) {
        TextView message = new TextView(this);
        message.setText(text);
        message.setTextSize(16);
        message.setPadding(dp(8), dp(16), dp(8), dp(16));
        content.addView(message);
    }

    private EditText addField(String label, String key, int defaultValue) {
        TextView caption = new TextView(this);
        caption.setText(label);
        caption.setTextSize(14);
        caption.setTextColor(0xFF333333);
        LinearLayout.LayoutParams captionParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        captionParams.topMargin = dp(8);
        content.addView(caption, captionParams);
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint("Nhập " + label.toLowerCase());
        input.setText(String.valueOf(getPreferences(MODE_PRIVATE).getInt(key, defaultValue)));
        content.addView(input);
        return input;
    }

    private void showAddRoom() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(8), dp(20), 0);
        EditText name = new EditText(this);
        name.setHint("Tên phòng");
        name.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | InputType.TYPE_TEXT_FLAG_AUTO_CORRECT);
        name.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_NEXT);
        form.addView(name);
        EditText rent = new EditText(this);
        rent.setHint("Giá thuê mỗi tháng");
        rent.setInputType(InputType.TYPE_CLASS_NUMBER);
        form.addView(rent);
        EditText note = new EditText(this);
        note.setHint("Ghi chú (không bắt buộc)");
        note.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | InputType.TYPE_TEXT_FLAG_AUTO_CORRECT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        note.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        form.addView(note);
        new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Thêm phòng").setView(form)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String roomName = name.getText().toString().trim();
                    String rentText = rent.getText().toString().trim();
                    if (roomName.isEmpty() || rentText.isEmpty()) {
                        Toast.makeText(this, "Vui lòng nhập tên phòng và giá thuê", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        long amount = Long.parseLong(rentText);
                        if (amount < 0 || database.addRoom(roomName, amount, note.getText().toString().trim()) == -1) {
                            Toast.makeText(this, "Không lưu được. Kiểm tra tên phòng hoặc giá thuê.", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Đã thêm phòng", Toast.LENGTH_SHORT).show();
                            showRooms();
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Giá thuê không hợp lệ", Toast.LENGTH_SHORT).show();
                    }
                }).setNegativeButton("Hủy", null).show();
    }

    private void saveSettings() {
        EditText[] fields = {electricPrice, waterPrice, trashFee, internetFee, collectionDay};
        int[] values = new int[fields.length];
        for (int i = 0; i < fields.length; i++) {
            String text = fields[i].getText().toString().trim();
            if (text.isEmpty()) {
                fields[i].setError("Nhập giá trị");
                fields[i].requestFocus();
                return;
            }
            try {
                values[i] = Integer.parseInt(text);
            } catch (NumberFormatException e) {
                fields[i].setError("Giá trị không hợp lệ");
                fields[i].requestFocus();
                return;
            }
            if (values[i] < 0 || (i == 4 && (values[i] < 1 || values[i] > 28))) {
                fields[i].setError(i == 4 ? "Ngày thu tiền phải từ 1 đến 28" : "Giá trị không được âm");
                fields[i].requestFocus();
                return;
            }
        }
        getPreferences(MODE_PRIVATE).edit().putInt("electric", values[0]).putInt("water", values[1])
                .putInt("trash", values[2]).putInt("internet", values[3])
                .putInt("collection_day", values[4]).apply();
        Toast.makeText(this, "Đã lưu cài đặt", Toast.LENGTH_SHORT).show();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
