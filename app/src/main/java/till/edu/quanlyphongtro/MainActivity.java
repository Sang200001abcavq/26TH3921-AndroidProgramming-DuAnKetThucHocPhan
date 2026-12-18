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
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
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

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF5F5F5);
        setContentView(root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(0, bars.top, 0, bars.bottom);
            return insets;
        });

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(12), dp(20), dp(12));
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(0xFFFFFFFF);
        Button roomsTab = new Button(this);
        roomsTab.setText("Quản lý phòng");
        Button settingsTab = new Button(this);
        settingsTab.setText("Giá dịch vụ");
        nav.addView(roomsTab, new LinearLayout.LayoutParams(0, dp(56), 1));
        nav.addView(settingsTab, new LinearLayout.LayoutParams(0, dp(56), 1));
        root.addView(nav);
        roomsTab.setOnClickListener(v -> showRooms());
        settingsTab.setOnClickListener(v -> showSettings());
        showRooms();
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
