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
    private EditText electricPrice, waterPrice, trashFee, internetFee, collectionDay, contractNoticeDays, residenceNoticeDays;
    private LinearLayout content;
    private TroDatabase database;
    private String roomFilter = "Tất cả";
    private String roomSearch = "";
    private String tenantStatusFilter = "Tất cả";
    private String invoiceRoomFilter = "Tất cả";
    private String invoiceMonthFilter = "Tất cả";
    private String invoiceStatusFilter = "Tất cả";
    private java.util.HashSet<Long> tenantFilterIds;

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
        int contractDays = getPreferences(MODE_PRIVATE).getInt("contract_notice_days", 10);
        int residenceDays = getPreferences(MODE_PRIVATE).getInt("residence_notice_days", 7);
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
        Cursor tenantCursor = database.tenants("Đang ở");
        boolean tenantAlert = false;
        while (tenantCursor.moveToNext()) {
            String end = tenantCursor.getString(4);
            long daysLeft = daysFromToday(end);
            if (daysLeft <= contractDays) {
                tenantAlert = true;
                addMessage((daysLeft < 0 ? "Hợp đồng đã quá hạn: " : "Hợp đồng sắp hết hạn: ")
                        + tenantCursor.getString(0) + " (" + tenantCursor.getString(2) + "), "
                        + (daysLeft < 0 ? Math.abs(daysLeft) + " ngày quá hạn" : "còn " + daysLeft + " ngày"));
            }
            if (tenantCursor.getInt(7) == 0
                    && daysFromToday(tenantCursor.getString(3)) <= -residenceDays) {
                tenantAlert = true;
                addMessage("Chưa đăng ký cư trú: " + tenantCursor.getString(0)
                        + " (" + tenantCursor.getString(2) + ")");
            }
        }
        tenantCursor.close();
        if (!tenantAlert) addMessage("Không có cảnh báo người thuê.");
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
        Spinner filter = new Spinner(this);
        String[] filters = {"Tất cả", "Trống", "Đang thuê"};
        filter.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, filters));
        filter.setSelection(java.util.Arrays.asList(filters).indexOf(roomFilter));
        content.addView(filter);
        filter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                String selected = filters[position];
                if (!selected.equals(roomFilter)) { roomFilter = selected; showRooms(); }
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });
        EditText search = textField("Tìm phòng theo tên");
        search.setText(roomSearch);
        content.addView(search);
        Button searchButton = new Button(this);
        searchButton.setText("Tìm kiếm");
        content.addView(searchButton);
        searchButton.setOnClickListener(v -> {
            roomSearch = search.getText().toString().trim();
            showRooms();
        });
        Button add = new Button(this);
        add.setText("Thêm phòng");
        content.addView(add);
        add.setOnClickListener(v -> showAddRoom());

        Cursor cursor = database.rooms(roomFilter, roomSearch);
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
            long roomId = cursor.getLong(0);
            String roomName = cursor.getString(1);
            long roomRent = cursor.getLong(2);
            String roomNote = cursor.getString(3);
            row.setOnClickListener(v -> showRoomDetails(roomId));
            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            Button editRoom = new Button(this);
            editRoom.setText("Sửa phòng");
            Button deleteRoom = new Button(this);
            deleteRoom.setText("Xóa phòng");
            LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            actionParams.setMargins(dp(4), 0, dp(4), 0);
            actions.addView(editRoom, actionParams);
            LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            deleteParams.setMargins(dp(4), 0, dp(4), 0);
            actions.addView(deleteRoom, deleteParams);
            content.addView(actions);
            editRoom.setOnClickListener(v -> showEditRoom(roomId, roomName, roomRent, roomNote));
            deleteRoom.setOnClickListener(v -> new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Xóa phòng")
                    .setMessage("Chỉ xóa được phòng chưa có người thuê hoặc hóa đơn.")
                    .setNegativeButton("Hủy", null)
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        if (!database.deleteRoom(roomId)) {
                            Toast.makeText(this, "Không thể xóa: phòng có người thuê hoặc hóa đơn.", Toast.LENGTH_LONG).show();
                        }
                        showRooms();
                    }).show());
        }
        cursor.close();
        if (!hasRooms) addMessage("Chưa có phòng. Nhấn “Thêm phòng” để bắt đầu.");
    }

    private void showRoomDetails(long roomId) {
        content.removeAllViews();
        addTitle("Chi tiết phòng");
        Cursor details = database.roomDetails(roomId);
        if (!details.moveToFirst()) {
            details.close();
            addMessage("Không tìm thấy phòng.");
            return;
        }
        String roomName = details.getString(0);
        addMessage(roomName);
        addMessage("Giá thuê: " + formatMoney(details.getLong(1)));
        addMessage("Trạng thái: " + (details.getInt(3) == 1 ? "Đang thuê" : "Trống"));
        if (details.getString(2) != null && !details.getString(2).isEmpty()) addMessage("Ghi chú: " + details.getString(2));
        details.close();

        addMessage("Người đang thuê");
        Cursor tenants = database.roomTenants(roomId);
        if (!tenants.moveToFirst()) addMessage("Phòng hiện không có người thuê.");
        else do {
            addMessage(tenants.getString(0) + " — hợp đồng đến " + tenants.getString(1));
        } while (tenants.moveToNext());
        tenants.close();

        addMessage("Hóa đơn gần đây");
        Cursor invoices = database.roomInvoices(roomId);
        if (!invoices.moveToFirst()) addMessage("Chưa có hóa đơn.");
        else do {
            addMessage(invoices.getInt(0) + "/" + invoices.getInt(1) + " — "
                    + formatMoney(invoices.getLong(2)) + " — "
                    + (invoices.getInt(3) == 1 ? "Đã thu" : "Chưa thu"));
        } while (invoices.moveToNext());
        invoices.close();
        Button openInvoices = new Button(this);
        openInvoices.setText("Mở hóa đơn");
        content.addView(openInvoices);
        openInvoices.setOnClickListener(v -> showInvoices());
        Button back = new Button(this);
        back.setText("Quay lại danh sách phòng");
        content.addView(back);
        back.setOnClickListener(v -> showRooms());
    }

    private void showInvoices() {
        content.removeAllViews();
        addTitle("Lịch sử hóa đơn");
        java.util.ArrayList<String> roomOptions = new java.util.ArrayList<>();
        roomOptions.add("Tất cả");
        Cursor roomsForFilter = database.invoiceRooms();
        while (roomsForFilter.moveToNext()) roomOptions.add(roomsForFilter.getString(1));
        roomsForFilter.close();
        Spinner roomFilterSpinner = new Spinner(this);
        roomFilterSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, roomOptions));
        roomFilterSpinner.setSelection(Math.max(0, roomOptions.indexOf(invoiceRoomFilter)));
        content.addView(roomFilterSpinner);
        String[] months = {"Tất cả","1","2","3","4","5","6","7","8","9","10","11","12"};
        Spinner monthFilterSpinner = new Spinner(this);
        monthFilterSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, months));
        monthFilterSpinner.setSelection(java.util.Arrays.asList(months).indexOf(invoiceMonthFilter));
        content.addView(monthFilterSpinner);
        String[] statuses = {"Tất cả","Chưa thu","Đã thu"};
        Spinner statusFilterSpinner = new Spinner(this);
        statusFilterSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statuses));
        statusFilterSpinner.setSelection(java.util.Arrays.asList(statuses).indexOf(invoiceStatusFilter));
        content.addView(statusFilterSpinner);
        android.widget.AdapterView.OnItemSelectedListener filterListener = new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                String roomValue = roomOptions.get(roomFilterSpinner.getSelectedItemPosition());
                String monthValue = months[monthFilterSpinner.getSelectedItemPosition()];
                String statusValue = statuses[statusFilterSpinner.getSelectedItemPosition()];
                if (!roomValue.equals(invoiceRoomFilter) || !monthValue.equals(invoiceMonthFilter)
                        || !statusValue.equals(invoiceStatusFilter)) {
                    invoiceRoomFilter = roomValue; invoiceMonthFilter = monthValue; invoiceStatusFilter = statusValue;
                    showInvoices();
                }
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        };
        roomFilterSpinner.setOnItemSelectedListener(filterListener);
        monthFilterSpinner.setOnItemSelectedListener(filterListener);
        statusFilterSpinner.setOnItemSelectedListener(filterListener);
        Button create = new Button(this);
        create.setText("Lập hóa đơn tháng");
        content.addView(create);
        create.setOnClickListener(v -> showCreateInvoice());

        Cursor cursor = database.invoices(invoiceRoomFilter, invoiceMonthFilter, invoiceStatusFilter);
        boolean found = false;
        while (cursor.moveToNext()) {
            found = true;
            long invoiceId = cursor.getLong(0);
            long invoiceElectricityOld = cursor.getLong(8);
            long invoiceElectricityNew = cursor.getLong(9);
            long invoiceWaterOld = cursor.getLong(10);
            long invoiceWaterNew = cursor.getLong(11);
            long invoiceRent = cursor.getLong(12);
            long invoiceElectricityRate = cursor.getLong(13);
            long invoiceWaterRate = cursor.getLong(14);
            long invoiceTrash = cursor.getLong(15);
            long invoiceInternet = cursor.getLong(16);
            long invoiceOther = cursor.getLong(17);
            String paidDate = cursor.getString(18);
            long invoiceTotal = cursor.getLong(6);
            String costDetails = invoiceRent > 0
                    ? "\\nTiền phòng: " + formatMoney(invoiceRent)
                    + "\\nTiền điện: " + formatMoney((invoiceElectricityNew-invoiceElectricityOld)*invoiceElectricityRate)
                    + "\\nTiền nước: " + formatMoney((invoiceWaterNew-invoiceWaterOld)*invoiceWaterRate)
                    + "\\nPhí rác/internet/khác: " + formatMoney(invoiceTrash+invoiceInternet+invoiceOther)
                    : "\\nChi tiết giá chưa được lưu cho hóa đơn cũ";
            TextView row = new TextView(this);
            row.setText(cursor.getString(1) + " — " + cursor.getInt(2) + "/" + cursor.getInt(3)
                    + "\nĐiện: " + invoiceElectricityOld + " → " + invoiceElectricityNew + " kWh"
                    + "\nNước: " + invoiceWaterOld + " → " + invoiceWaterNew + " m³"
                    + costDetails
                    + "\nTổng: " + formatMoney(invoiceTotal)
                    + "\nTrạng thái: " + (cursor.getInt(7) == 1 ? "Đã thu" + (paidDate == null ? "" : " ngày " + paidDate) : "Chưa thu"));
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
                    + "\nĐiện: " + invoiceElectricityOld + " → " + invoiceElectricityNew + " kWh"
                    + "\nNước: " + invoiceWaterOld + " → " + invoiceWaterNew + " m³"
                    + costDetails
                    + "\nTổng tiền: " + formatMoney(invoiceTotal);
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
                paid.setOnClickListener(v -> new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Xác nhận thu tiền")
                        .setMessage("Đánh dấu hóa đơn là đã thu hôm nay?")
                        .setNegativeButton("Hủy", null)
                        .setPositiveButton("Đã thu", (dialog, which) -> {
                            database.markInvoicePaid(invoiceId);
                            showInvoices();
                        }).show());
                if (database.isLatestUnpaidInvoice(invoiceId)) {
                    Button edit = new Button(this);
                    edit.setText("Sửa hóa đơn");
                    content.addView(edit);
                    edit.setOnClickListener(v -> showEditInvoice(invoiceId, invoiceElectricityOld,
                            invoiceElectricityNew, invoiceWaterOld, invoiceWaterNew, invoiceOther,
                            invoiceRent, invoiceElectricityRate, invoiceWaterRate, invoiceTrash, invoiceInternet));
                    Button delete = new Button(this);
                    delete.setText("Xóa hóa đơn");
                    content.addView(delete);
                    delete.setOnClickListener(v -> new androidx.appcompat.app.AlertDialog.Builder(this)
                            .setTitle("Xóa hóa đơn")
                            .setMessage("Chỉ xóa hóa đơn chưa thu mới nhất của phòng.")
                            .setNegativeButton("Hủy", null)
                            .setPositiveButton("Xóa", (dialog, which) -> {
                                database.deleteInvoice(invoiceId);
                                showInvoices();
                            }).show());
                }
            } else {
                Button undoPaid = new Button(this);
                undoPaid.setText("Hủy thu tiền");
                content.addView(undoPaid);
                undoPaid.setOnClickListener(v -> new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Hủy ghi nhận thu tiền")
                        .setMessage("Đưa hóa đơn về trạng thái chưa thu?")
                        .setNegativeButton("Giữ nguyên", null)
                        .setPositiveButton("Hủy thu", (dialog, which) -> {
                            database.unmarkInvoicePaid(invoiceId);
                            showInvoices();
                        }).show());
            }
        }
        cursor.close();
        if (!found) addMessage("Chưa có hóa đơn.");
    }

    private void showCreateInvoice() {
        Cursor roomCursor = database.occupiedInvoiceRooms();
        java.util.ArrayList<Long> roomIds = new java.util.ArrayList<>();
        java.util.ArrayList<Long> rents = new java.util.ArrayList<>();
        java.util.ArrayList<String> roomNames = new java.util.ArrayList<>();
        while (roomCursor.moveToNext()) {
            roomIds.add(roomCursor.getLong(0)); roomNames.add(roomCursor.getString(1)); rents.add(roomCursor.getLong(2));
        }
        roomCursor.close();
        if (roomIds.isEmpty()) {
            Toast.makeText(this, "Cần có phòng đang được thuê để lập hóa đơn.", Toast.LENGTH_SHORT).show();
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
        EditText year = numericField("Năm", String.valueOf(today.get(java.util.Calendar.YEAR)));
        form.addView(month); form.addView(year);
        EditText electricityOld = numericField("Chỉ số điện cũ", "");
        EditText electricityNew = numericField("Chỉ số điện mới", "");
        EditText waterOld = numericField("Chỉ số nước cũ", "");
        EditText waterNew = numericField("Chỉ số nước mới", "");
        EditText otherFee = numericField("Phí khác", "0");
        form.addView(electricityOld); form.addView(electricityNew);
        form.addView(waterOld); form.addView(waterNew); form.addView(otherFee);
        android.content.SharedPreferences prefs = getPreferences(MODE_PRIVATE);
        int electricRate = prefs.getInt("electric", 3500);
        int waterRate = prefs.getInt("water", 15000);
        int trash = prefs.getInt("trash", 20000);
        int internet = prefs.getInt("internet", 50000);
        populateOldReadings(roomIds.get(0), electricityOld, waterOld);
        room.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                populateOldReadings(roomIds.get(position), electricityOld, waterOld);
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });

        new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Lập hóa đơn").setView(form)
                .setPositiveButton("Tính tiền", (dialog, which) -> {
                    try {
                        int invoiceMonth = Integer.parseInt(month.getText().toString().trim());
                        int invoiceYear = Integer.parseInt(year.getText().toString().trim());
                        long eOld = Long.parseLong(electricityOld.getText().toString().trim());
                        long eNew = Long.parseLong(electricityNew.getText().toString().trim());
                        long wOld = Long.parseLong(waterOld.getText().toString().trim());
                        long wNew = Long.parseLong(waterNew.getText().toString().trim());
                        long extra = Long.parseLong(otherFee.getText().toString().trim());
                        if (invoiceMonth < 1 || invoiceMonth > 12 || invoiceYear < 2000 || eOld < 0 || wOld < 0
                                || eNew < eOld || wNew < wOld || extra < 0) {
                            Toast.makeText(this, "Chỉ số mới phải lớn hơn hoặc bằng chỉ số cũ.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        long rent = rents.get(room.getSelectedItemPosition());
                        long electricityCost = (eNew-eOld) * electricRate;
                        long waterCost = (wNew-wOld) * waterRate;
                        long total = rent + electricityCost + waterCost + trash + internet + extra;
                        String summary = "Tiền phòng: " + formatMoney(rent)
                                + "\\nTiền điện: " + formatMoney(electricityCost)
                                + "\\nTiền nước: " + formatMoney(waterCost)
                                + "\\nPhí rác: " + formatMoney(trash)
                                + "\\nPhí internet: " + formatMoney(internet)
                                + "\\nPhí khác: " + formatMoney(extra)
                                + "\\nTổng tiền: " + formatMoney(total);
                        new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Xác nhận hóa đơn")
                                .setMessage(summary).setNegativeButton("Quay lại", null)
                                .setPositiveButton("Lưu", (confirm, confirmWhich) -> {
                                    long result = database.addInvoice(roomIds.get(room.getSelectedItemPosition()),
                                            invoiceMonth, invoiceYear, eOld, eNew, wOld, wNew, rent,
                                            electricRate, waterRate, trash, internet, extra, total);
                                    if (result == -1) {
                                        invoiceRoomFilter = roomNames.get(room.getSelectedItemPosition());
                                        invoiceMonthFilter = String.valueOf(invoiceMonth);
                                        invoiceStatusFilter = "Tất cả";
                                        Toast.makeText(this, "Kỳ này đã có hóa đơn; đã mở hóa đơn hiện tại.", Toast.LENGTH_SHORT).show();
                                        showInvoices();
                                    } else {
                                        Toast.makeText(this, "Đã lưu hóa đơn.", Toast.LENGTH_SHORT).show();
                                        showInvoices();
                                    }
                                }).show();
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Nhập đủ chỉ số và kiểm tra tháng, năm.", Toast.LENGTH_SHORT).show();
                    }
                }).setNegativeButton("Hủy", null).show();
    }

    private void populateOldReadings(long roomId, EditText electricityOld, EditText waterOld) {
        Cursor readings = database.lastMeterReadings(roomId);
        if (readings.moveToFirst()) {
            electricityOld.setText(String.valueOf(readings.getLong(0)));
            waterOld.setText(String.valueOf(readings.getLong(1)));
        } else {
            electricityOld.setText("");
            waterOld.setText("");
        }
        readings.close();
    }

    private void showEditInvoice(long invoiceId, long electricityOldValue, long electricityNewValue,
                                 long waterOldValue, long waterNewValue, long otherValue,
                                 long rent, long electricityRate, long waterRate, long trash, long internet) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(8), dp(20), 0);
        EditText electricityOld = numericField("Chỉ số điện cũ", String.valueOf(electricityOldValue));
        EditText electricityNew = numericField("Chỉ số điện mới", String.valueOf(electricityNewValue));
        EditText waterOld = numericField("Chỉ số nước cũ", String.valueOf(waterOldValue));
        EditText waterNew = numericField("Chỉ số nước mới", String.valueOf(waterNewValue));
        EditText other = numericField("Phí khác", String.valueOf(otherValue));
        form.addView(electricityOld); form.addView(electricityNew);
        form.addView(waterOld); form.addView(waterNew); form.addView(other);
        new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Sửa hóa đơn chưa thu")
                .setView(form).setNegativeButton("Hủy", null)
                .setPositiveButton("Tính và lưu", (dialog, which) -> {
                    try {
                        long eOld = Long.parseLong(electricityOld.getText().toString());
                        long eNew = Long.parseLong(electricityNew.getText().toString());
                        long wOld = Long.parseLong(waterOld.getText().toString());
                        long wNew = Long.parseLong(waterNew.getText().toString());
                        long extra = Long.parseLong(other.getText().toString());
                        if (eOld < 0 || wOld < 0 || eNew < eOld || wNew < wOld || extra < 0) {
                            Toast.makeText(this, "Chỉ số mới phải lớn hơn hoặc bằng chỉ số cũ.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        long total = rent + (eNew-eOld)*electricityRate + (wNew-wOld)*waterRate + trash + internet + extra;
                        boolean updated = database.updateInvoice(invoiceId, eOld, eNew, wOld, wNew, extra, total);
                        Toast.makeText(this, updated ? "Đã cập nhật hóa đơn" : "Hóa đơn không còn đủ điều kiện sửa",
                                Toast.LENGTH_SHORT).show();
                        showInvoices();
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Nhập các chỉ số hợp lệ.", Toast.LENGTH_SHORT).show();
                    }
                }).show();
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
        Spinner statusFilter = new Spinner(this);
        String[] tenantFilters = {"Tất cả", "Đang ở", "Đã trả phòng"};
        statusFilter.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, tenantFilters));
        statusFilter.setSelection(java.util.Arrays.asList(tenantFilters).indexOf(tenantStatusFilter));
        content.addView(statusFilter);
        statusFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                String selected = tenantFilters[position];
                if (!selected.equals(tenantStatusFilter)) { tenantStatusFilter = selected; showTenants(); }
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });
        if (tenantFilterIds != null) {
            Button clearFilter = new Button(this);
            clearFilter.setText("Bỏ lọc cảnh báo");
            content.addView(clearFilter);
            clearFilter.setOnClickListener(v -> { tenantFilterIds = null; showTenants(); });
        }
        int contractDays = getPreferences(MODE_PRIVATE).getInt("contract_notice_days", 10);
        int residenceDays = getPreferences(MODE_PRIVATE).getInt("residence_notice_days", 7);
        Cursor alertCounts = database.tenantAlertCounts(contractDays, residenceDays);
        int expiring = 0, residenceAlerts = 0;
        if (alertCounts.moveToFirst()) {
            expiring = alertCounts.isNull(0) ? 0 : alertCounts.getInt(0);
            residenceAlerts = alertCounts.isNull(1) ? 0 : alertCounts.getInt(1);
        }
        alertCounts.close();
        if (expiring + residenceAlerts > 0) {
            Button alert = new Button(this);
            alert.setAllCaps(false);
            alert.setText(expiring + " hợp đồng sắp hết hạn, " + residenceAlerts + " người chưa đăng ký cư trú");
            content.addView(alert);
            alert.setOnClickListener(v -> {
                tenantFilterIds = new java.util.HashSet<>();
                Cursor matches = database.tenantsNeedingAttention(contractDays, residenceDays);
                while (matches.moveToNext()) tenantFilterIds.add(matches.getLong(0));
                matches.close();
                showTenants();
            });
        }
        Button add = new Button(this);
        add.setText("Thêm người thuê");
        content.addView(add);
        add.setOnClickListener(v -> showAddTenant());
        Cursor cursor = database.tenants(tenantStatusFilter);
        boolean found = false;
        while (cursor.moveToNext()) {
            long tenantId = cursor.getLong(9);
            if (tenantFilterIds != null && !tenantFilterIds.contains(tenantId)) continue;
            found = true;
            TextView row = new TextView(this);
            row.setText(cursor.getString(0) + "\n" + cursor.getString(2)
                    + "\nĐiện thoại: " + (cursor.getString(1) == null ? "" : cursor.getString(1))
                    + "\nHợp đồng đến: " + cursor.getString(4)
                    + (cursor.getInt(6) == 1 && !contractAlertLabel(cursor.getString(4)).isEmpty() ? "\n" + contractAlertLabel(cursor.getString(4)) : "")
                    + "\nTiền cọc: " + formatMoney(cursor.getLong(5))
                    + "\nTrạng thái thuê: " + (cursor.getInt(6) == 1 ? "Đang thuê" : "Đã trả phòng")
                    + "\nCư trú: " + (cursor.getInt(7) == 1 ? "Đã đăng ký" : "Chưa đăng ký")
                    + (cursor.getString(8) != null ? "\nNgày đăng ký: " + cursor.getString(8) : "")
                    + (cursor.getInt(6) == 1 && cursor.getInt(7) == 0 && !residenceAlertLabel(cursor.getString(3)).isEmpty() ? "\n" + residenceAlertLabel(cursor.getString(3)) : ""));
            row.setTextSize(16);
            row.setPadding(dp(16), dp(14), dp(16), dp(14));
            row.setBackgroundColor(0xFFFFFFFF);
            content.addView(row);
            long tenantDeposit = cursor.getLong(5);
            long tenantRoomId = cursor.getLong(10);
            String tenantName = cursor.getString(0);
            String tenantPhone = cursor.getString(1);
            String tenantContractEnd = cursor.getString(4);
            Button editTenant = new Button(this);
            editTenant.setText("Sửa hồ sơ");
            content.addView(editTenant);
            editTenant.setOnClickListener(v -> showEditTenant(tenantId, tenantName, tenantPhone,
                    tenantContractEnd, tenantDeposit));
            if (cursor.getInt(6) == 1) {
                if (cursor.getInt(7) == 0) {
                    Button residence = new Button(this);
                    residence.setText("Đánh dấu đã đăng ký cư trú");
                    content.addView(residence);
                    residence.setOnClickListener(v -> showRegisterResidence(tenantId));
                }
                Button extend = new Button(this);
                extend.setText("Gia hạn hợp đồng");
                content.addView(extend);
                extend.setOnClickListener(v -> showExtendContract(tenantId, tenantContractEnd));
            }
            if (cursor.getInt(6) == 1) {
                Button checkout = new Button(this);
                checkout.setText("Trả phòng");
                content.addView(checkout);
                checkout.setOnClickListener(v -> {
                    long depositAmount = tenantDeposit;
                    boolean unpaid = database.hasUnpaidInvoices(tenantRoomId);
                    String message = "Tiền cọc cần hoàn lại: " + formatMoney(depositAmount)
                            + (unpaid ? "\nCảnh báo: phòng còn hóa đơn chưa thu." : "");
                    new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Xác nhận trả phòng")
                            .setMessage(message).setNegativeButton("Hủy", null)
                            .setPositiveButton("Xác nhận", (dialog, which) -> {
                                database.checkoutTenant(tenantId);
                                showTenants();
                            }).show();
                });
            } else {
                Button delete = new Button(this);
                delete.setText("Xóa người thuê");
                content.addView(delete);
                delete.setOnClickListener(v -> new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Xóa hồ sơ người thuê")
                        .setMessage("Hóa đơn của phòng vẫn được giữ lại.")
                        .setNegativeButton("Hủy", null)
                        .setPositiveButton("Xóa", (dialog, which) -> {
                            database.deleteTenant(tenantId);
                            showTenants();
                        }).show());
            }
        }
        if (tenantFilterIds != null && !found) {
            addMessage("Không có người thuê phù hợp với cảnh báo.");
        }
        cursor.close();
        if (!found) addMessage("Chưa có người thuê.");
    }

    private void showRegisterResidence(long tenantId) {
        EditText date = textField("Ngày đăng ký (yyyy-MM-dd)");
        date.setText(new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                .format(new java.util.Date()));
        new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Đăng ký cư trú")
                .setView(date).setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String value = date.getText().toString().trim();
                    if (!value.matches("\\d{4}-\\d{2}-\\d{2}")) {
                        Toast.makeText(this, "Nhập ngày theo dạng yyyy-MM-dd.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    database.markResidenceRegistered(tenantId, value);
                    showTenants();
                }).show();
    }

    private String contractAlertLabel(String endDate) {
        long days = daysFromToday(endDate);
        int threshold = getPreferences(MODE_PRIVATE).getInt("contract_notice_days", 10);
        if (days < 0) return "Quá hạn hợp đồng " + Math.abs(days) + " ngày";
        if (days <= threshold) return "Còn " + days + " ngày";
        return "";
    }

    private String residenceAlertLabel(String moveInDate) {
        long days = daysFromToday(moveInDate);
        int threshold = getPreferences(MODE_PRIVATE).getInt("residence_notice_days", 7);
        return days >= threshold ? "Chưa đăng ký cư trú (" + days + " ngày)" : "";
    }

    private long daysFromToday(String dateText) {
        try {
            java.text.SimpleDateFormat format = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
            format.setLenient(false);
            java.util.Date date = format.parse(dateText);
            java.util.Calendar target = java.util.Calendar.getInstance();
            target.setTime(date);
            java.util.Calendar today = java.util.Calendar.getInstance();
            target.set(java.util.Calendar.HOUR_OF_DAY, 0); target.set(java.util.Calendar.MINUTE, 0);
            target.set(java.util.Calendar.SECOND, 0); target.set(java.util.Calendar.MILLISECOND, 0);
            today.set(java.util.Calendar.HOUR_OF_DAY, 0); today.set(java.util.Calendar.MINUTE, 0);
            today.set(java.util.Calendar.SECOND, 0); today.set(java.util.Calendar.MILLISECOND, 0);
            return (target.getTimeInMillis() - today.getTimeInMillis()) / 86400000L;
        } catch (java.text.ParseException e) {
            return Long.MAX_VALUE;
        }
    }

    private void showEditTenant(long tenantId, String currentName, String currentPhone,
                                String currentEnd, long currentDeposit) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(8), dp(20), 0);
        EditText name = textField("Họ tên");
        name.setText(currentName);
        EditText phone = textField("Số điện thoại");
        phone.setText(currentPhone == null ? "" : currentPhone);
        phone.setInputType(InputType.TYPE_CLASS_PHONE);
        EditText end = textField("Ngày hết hạn hợp đồng (yyyy-MM-dd)");
        end.setText(currentEnd == null ? "" : currentEnd);
        EditText deposit = numericField("Tiền đặt cọc", String.valueOf(currentDeposit));
        form.addView(name); form.addView(phone); form.addView(end); form.addView(deposit);
        new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Sửa hồ sơ người thuê")
                .setView(form).setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String tenantName = name.getText().toString().trim();
                    String contractEnd = end.getText().toString().trim();
                    try {
                        long amount = Long.parseLong(deposit.getText().toString().trim());
                        if (tenantName.isEmpty() || !contractEnd.matches("\\d{4}-\\d{2}-\\d{2}")
                                || amount < 0 || !database.updateTenant(tenantId, tenantName,
                                phone.getText().toString().trim(), contractEnd, amount)) {
                            Toast.makeText(this, "Kiểm tra họ tên, ngày hợp đồng và tiền cọc.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        showTenants();
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Tiền cọc không hợp lệ.", Toast.LENGTH_SHORT).show();
                    }
                }).show();
    }

    private void showExtendContract(long tenantId, String currentEnd) {
        EditText end = textField("Ngày hết hạn mới (yyyy-MM-dd)");
        end.setText(currentEnd == null ? "" : currentEnd);
        new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Gia hạn hợp đồng").setView(end)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String newEnd = end.getText().toString().trim();
                    if (!newEnd.matches("\\d{4}-\\d{2}-\\d{2}")
                            || (currentEnd != null && newEnd.compareTo(currentEnd) <= 0)) {
                        Toast.makeText(this, "Ngày mới phải sau ngày hết hạn hiện tại.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    database.extendTenantContract(tenantId, newEnd);
                    showTenants();
                }).show();
    }

    private void showAddTenant() {
        Cursor rooms = database.invoiceRooms();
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
        Spinner residenceStatus = new Spinner(this);
        String[] residenceOptions = {"Chưa đăng ký cư trú", "Đã đăng ký cư trú"};
        residenceStatus.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, residenceOptions));
        form.addView(residenceStatus);
        EditText residenceDate = textField("Ngày đăng ký (yyyy-MM-dd)");
        form.addView(residenceDate);
        residenceDate.setVisibility(android.view.View.GONE);
        residenceStatus.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                residenceDate.setVisibility(position == 1 ? android.view.View.VISIBLE : android.view.View.GONE);
                if (position == 1 && residenceDate.getText().length() == 0) {
                    residenceDate.setText(new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                            .format(new java.util.Date()));
                }
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });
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
                        boolean registered = residenceStatus.getSelectedItemPosition() == 1;
                        String registeredDate = residenceDate.getText().toString().trim();
                        if (registered && !registeredDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
                            Toast.makeText(this, "Nhập ngày đăng ký theo dạng yyyy-MM-dd.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (amount < 0 || database.addTenant(tenantName, phone.getText().toString().trim(),
                                roomIds.get(room.getSelectedItemPosition()), startDate, endDate, amount,
                                registered, registeredDate) == -1) {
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
        contractNoticeDays = addField("Nhắc hợp đồng trước (số ngày)", "contract_notice_days", 10);
        residenceNoticeDays = addField("Nhắc cư trú sau (số ngày)", "residence_notice_days", 7);
        Cursor savedSettings = database.settings();
        if (savedSettings.moveToFirst()) {
            electricPrice.setText(String.valueOf(savedSettings.getInt(0)));
            waterPrice.setText(String.valueOf(savedSettings.getInt(1)));
            trashFee.setText(String.valueOf(savedSettings.getInt(2)));
            internetFee.setText(String.valueOf(savedSettings.getInt(3)));
            collectionDay.setText(String.valueOf(savedSettings.getInt(4)));
            contractNoticeDays.setText(String.valueOf(savedSettings.getInt(5)));
            residenceNoticeDays.setText(String.valueOf(savedSettings.getInt(6)));
        }
        savedSettings.close();
        addMessage("Giới hạn đề tài: ứng dụng chưa hỗ trợ sao lưu và khôi phục dữ liệu.");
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

    private void showEditRoom(long roomId, String currentName, long currentRent, String currentNote) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(8), dp(20), 0);
        EditText name = textField("Tên phòng");
        name.setText(currentName);
        EditText rent = numericField("Giá thuê mỗi tháng", String.valueOf(currentRent));
        EditText note = textField("Ghi chú");
        note.setText(currentNote == null ? "" : currentNote);
        form.addView(name); form.addView(rent); form.addView(note);
        new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Sửa phòng").setView(form)
                .setNegativeButton("Hủy", null)
                .setNeutralButton("Xóa phòng", (dialog, which) -> {
                    if (!database.deleteRoom(roomId)) {
                        Toast.makeText(this, "Không thể xóa: phòng đang có người thuê hoặc đã có hóa đơn.",
                                Toast.LENGTH_LONG).show();
                    }
                    showRooms();
                })
                .setPositiveButton("Lưu", (dialog, which) -> {
                    try {
                        String roomName = name.getText().toString().trim();
                        long amount = Long.parseLong(rent.getText().toString().trim());
                        if (roomName.isEmpty() || amount < 0
                                || !database.updateRoom(roomId, roomName, amount, note.getText().toString().trim())) {
                            Toast.makeText(this, "Không lưu được thay đổi phòng.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        showRooms();
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Giá thuê không hợp lệ.", Toast.LENGTH_SHORT).show();
                    }
                }).show();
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
        EditText[] fields = {electricPrice, waterPrice, trashFee, internetFee, collectionDay,
                contractNoticeDays, residenceNoticeDays};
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
                .putInt("collection_day", values[4])
                .putInt("contract_notice_days", values[5])
                .putInt("residence_notice_days", values[6]).apply();
        database.saveSettings(values[0], values[1], values[2], values[3], values[4], values[5], values[6]);
        Toast.makeText(this, "Đã lưu cài đặt", Toast.LENGTH_SHORT).show();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
