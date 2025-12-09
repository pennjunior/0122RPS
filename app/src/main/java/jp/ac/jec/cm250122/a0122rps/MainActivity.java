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
    private TextView txtWinStreak;  // NEW: Display win streak
    private Button btnStart;
    private Button btnNext;
    private ImageView imgCpu;
    private int selectedItem = -1;
    private int winCount = 0;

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

        // Initialize views
        txtInfo = findViewById(R.id.txtinfo);
        txtWinStreak = findViewById(R.id.txtWinStreak);  // NEW
        btnStart = findViewById(R.id.btnStart);
        btnNext = findViewById(R.id.btnNext);
        imgCpu = findViewById(R.id.imgCpu);

        items = new ImageView[3];
        items[0] = findViewById(R.id.imageGu);
        items[1] = findViewById(R.id.imagChoki);
        items[2] = findViewById(R.id.imagePa);

        // Player image click handlers
        for (int i = 0; i < items.length; i++) {
            int index = i;
            items[i].setOnClickListener(view -> onClickImage(index));
        }

        // "勝負!" button
        btnStart.setOnClickListener(v -> {
            if (selectedItem == -1) return;

            // Generate CPU's hand
            int cpu = new Random().nextInt(3);
            int[] itemRes = {R.drawable.j_gu02, R.drawable.j_ch02, R.drawable.j_pa02};
            imgCpu.setImageResource(itemRes[cpu]);

            // Judge the result
            judgeJanken(cpu);

            // State③: Disable selection, enable "Next"
            for (ImageView img : items) img.setEnabled(false);
            btnStart.setEnabled(false);
            btnNext.setEnabled(true);
            imgCpu.setVisibility(View.VISIBLE);
        });

        // "次の戦い" button
        btnNext.setOnClickListener(v -> resetGameState());

        // Set initial state
        resetGameState();
    }

    // When player selects a hand
    private void onClickImage(int index) {
        selectedItem = index;

        // Highlight selected item
        for (int i = 0; i < items.length; i++) {
            items[i].setBackgroundColor(i == index ? Color.parseColor("#FFD700") : Color.WHITE);
        }

        // State②: Enable "勝負!" button
        btnStart.setEnabled(true);
    }

    // Reset to initial state or after "Next Battle"
    private void resetGameState() {
        txtInfo.setText(R.string.default_message);
        txtInfo.setTextColor(Color.BLACK);

        // State①: Enable hand selection
        for (ImageView img : items) {
            img.setEnabled(true);
            img.setBackgroundColor(Color.WHITE);
        }

        btnStart.setEnabled(false);
        btnNext.setEnabled(false);
        imgCpu.setVisibility(View.INVISIBLE);
        selectedItem = -1;

        // Update win streak display
        updateWinStreakDisplay();
    }

    // Judge the game result
    private void judgeJanken(int cpu) {
        txtInfo.setTextColor(Color.RED);

        if (selectedItem == cpu) {
            // Draw
            txtInfo.setText(getString(R.string.draw));
            txtInfo.setTextColor(Color.parseColor("#FF9800"));  // Orange for draw
            winCount = 0;
        } else if ((selectedItem == 0 && cpu == 1) ||  // Rock beats Scissors
                (selectedItem == 1 && cpu == 2) ||  // Scissors beats Paper
                (selectedItem == 2 && cpu == 0)) {  // Paper beats Rock
            // Win
            winCount++;
            txtInfo.setText(getString(R.string.format_win_info, winCount));
            txtInfo.setTextColor(Color.parseColor("#4CAF50"));  // Green for win
        } else {
            // Lose
            txtInfo.setText(getString(R.string.lose));
            txtInfo.setTextColor(Color.RED);
            winCount = 0;
        }

        // Update win streak display
        updateWinStreakDisplay();
    }

    // NEW: Update the win streak display
    private void updateWinStreakDisplay() {
        if (winCount > 0) {
            txtWinStreak.setText(getString(R.string.format_win_streak, winCount));
            txtWinStreak.setVisibility(View.VISIBLE);
            txtWinStreak.setTextColor(Color.parseColor("#4CAF50"));  // Green
            txtWinStreak.setTextSize(24);
        } else {
            txtWinStreak.setVisibility(View.GONE);
        }
    }
}