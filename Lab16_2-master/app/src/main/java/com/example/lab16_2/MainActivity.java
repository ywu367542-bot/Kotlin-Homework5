package com.example.lab16_2;

import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private final ArrayList<String> items = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    // 定義 Provider 的 Uri
    private final Uri uri = Uri.parse("content://com.example.lab16");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 宣告 Adapter 並連結 ListView
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        ((ListView) findViewById(R.id.listView)).setAdapter(adapter);
        // 設定監聽器
        setListener();
    }

    // 設定監聽器
    private void setListener() {
        EditText edBook = findViewById(R.id.edBook);
        EditText edPrice = findViewById(R.id.edPrice);

        ((Button) findViewById(R.id.btnInsert)).setOnClickListener(v -> {
            String name = edBook.getText().toString();
            String price = edPrice.getText().toString();
            // 判斷是否有填入書名或價格
            if (name.isEmpty() || price.isEmpty())
                showToast("欄位請勿留空");
            else {
                ContentValues values = new ContentValues();
                values.put("book", name);
                values.put("price", price);
                // 透過 Resolver 向 Provider 新增一筆書籍紀錄，並取得該紀錄的 Uri
                Uri contentUri = getContentResolver().insert(uri, values);
                // 判斷此紀錄的 Uri 是否為 null，若不是則新增成功
                if (contentUri != null) {
                    showToast("新增:" + name + ",價格:" + price);
                    cleanEditText();
                } else
                    showToast("新增失敗");
            }
        });

        ((Button) findViewById(R.id.btnUpdate)).setOnClickListener(v -> {
            String name = edBook.getText().toString();
            String price = edPrice.getText().toString();
            // 判斷是否有填入書名或價格
            if (name.isEmpty() || price.isEmpty())
                showToast("欄位請勿留空");
            else {
                ContentValues values = new ContentValues();
                values.put("price", price);
                // 透過 Resolver 向 Provider 更新特定書籍的價格，並取得更新的筆數
                int count = getContentResolver().update(uri, values, name, null);
                // 判斷更新筆數是否大於零，若是則更新成功
                if (count > 0) {
                    showToast("更新:" + name + ",價格:" + price);
                    cleanEditText();
                } else
                    showToast("更新失敗");
            }
        });

        ((Button) findViewById(R.id.btnDelete)).setOnClickListener(v -> {
            String name = edBook.getText().toString();
            // 判斷是否有填入書名
            if (name.isEmpty())
                showToast("書名請勿留空");
            else {
                // 透過 Resolver 向 Provider 刪除特定書籍，並取得刪除的筆數
                int count = getContentResolver().delete(uri, name, null);
                // 判斷刪除筆數是否大於零，若是則刪除成功
                if (count > 0) {
                    showToast("刪除:" + name);
                    cleanEditText();
                } else
                    showToast("刪除失敗");
            }
        });

        ((Button) findViewById(R.id.btnQuery)).setOnClickListener(v -> {
            String name = edBook.getText().toString();
            // 若無輸入書名則條件為 null，反之條件為特定書名
            String selection = name.isEmpty() ? null : name;
            // 透過 Resolver 向 Provider 查詢書籍，並取得 Cursor
            Cursor c = getContentResolver().query(uri, null, selection, null, null);
            if (c == null) return; // 若 Cursor 為 null 則返回
            c.moveToFirst(); // 從第一筆開始輸出
            items.clear(); // 清空舊資料
            showToast("共有" + c.getCount() + "筆資料");
            for (int i = 0; i < c.getCount(); i++) {
                // 加入新資料
                items.add("書名:" + c.getString(0) + "\t\t\t\t價格:" + c.getInt(1));
                c.moveToNext(); // 移動到下一筆
            }
            adapter.notifyDataSetChanged(); // 更新列表資料
            c.close(); // 關閉 Cursor
        });
    }

    // 建立 showToast 方法顯示 Toast 訊息
    private void showToast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }

    // 清空輸入的書名與價格
    private void cleanEditText() {
        ((EditText) findViewById(R.id.edBook)).setText("");
        ((EditText) findViewById(R.id.edPrice)).setText("");
    }
}
