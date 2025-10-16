package jp.ac.jec.cm250122.a0122rps;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Random;

public class MainActivity extends AppCompatActivity {
    private ImageView[] items;
    private TextView txtInfo;
    private Button btnStart;   // 勝負!
    private Button btnNext;    // 次の戦い
    private ImageView imgCpu;
    private int selectedItem = -1;
    private int winCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.txtCpu), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        txtInfo = findViewById(R.id.txtinfo);
        btnStart = findViewById(R.id.btnStart);
        btnNext = findViewById(R.id.btnNext);
        imgCpu = findViewById(R.id.imgCpu);

        items = new ImageView[3];
        items[0] = findViewById(R.id.imageGu);
        items[1] = findViewById(R.id.imagChoki);
        items[2] = findViewById(R.id.imagePa);

        // --- プレイヤー画像クリック ---
        for (int i = 0; i < items.length; i++) {
            int index = i;
            items[i].setOnClickListener(view -> onClickImage(index));
        }

        // --- 「勝負!」ボタン ---
        btnStart.setOnClickListener(v -> {
            if (selectedItem == -1) return;

            int cpu = new Random().nextInt(3);
            int[] itemRes = {R.drawable.j_gu02, R.drawable.j_ch02, R.drawable.j_pa02};
            imgCpu.setImageResource(itemRes[cpu]);

            judgeJanken(cpu);

            // 状態③
            for (ImageView img : items) img.setEnabled(false);
            btnStart.setEnabled(false);
            btnNext.setEnabled(true);
            imgCpu.setVisibility(View.VISIBLE);
        });

        // --- 「次の戦い」ボタン ---
        btnNext.setOnClickListener(v -> resetGameState());

        // 初期状態に設定
        resetGameState();
    }

    // プレイヤーの手がクリックされた時
    private void onClickImage(int index) {
        selectedItem = index;

        for (int i = 0; i < items.length; i++) {
            items[i].setBackgroundColor(i == index ? Color.RED : Color.WHITE);
        }

        // 状態②
        btnStart.setEnabled(true);
    }

    // 初期状態または次の戦い押下時に呼ぶ
    private void resetGameState() {
        txtInfo.setText("何連勝できるかな?");
        txtInfo.setTextColor(Color.BLACK);

        for (ImageView img : items) {
            img.setEnabled(true);
            img.setBackgroundColor(Color.WHITE);
        }

        btnStart.setEnabled(false);
        btnNext.setEnabled(false);
        imgCpu.setVisibility(View.INVISIBLE);
        selectedItem = -1;
    }

    // 勝負判定
    private void judgeJanken(int cpu) {
        txtInfo.setTextColor(Color.RED);

        if (selectedItem == cpu) {
            txtInfo.setText(getString(R.string.draw));
            winCount = 0;
        } else if ((selectedItem == 0 && cpu == 1) ||
                (selectedItem == 1 && cpu == 2) ||
                (selectedItem == 2 && cpu == 0)) {
            winCount++;
            txtInfo.setText(getString(R.string.format_win_info, winCount));
        } else {
            txtInfo.setText(getString(R.string.lose));
            winCount = 0;
        }
    }
}
