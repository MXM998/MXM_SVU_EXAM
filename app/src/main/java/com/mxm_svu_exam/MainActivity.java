package com.mxm_svu_exam;

import android.animation.ObjectAnimator;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText etAssignment, etExam;
    private TextView tvMinWithoutHelp, tvMinWithHelp, tvResult, tvResultMessage;
    private View indicatorSuccess, indicatorWarning, indicatorError;
    private CardView cardResult;

    private int developerClickCount = 0;
    private long lastDeveloperClickTime = 0;
    private static final int REQUIRED_CLICKS = 3;
    private static final long MAX_CLICK_INTERVAL = 2000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        }

        setContentView(R.layout.activity_main);

        initializeViews();
        setupListeners();
        setupDeveloperEasterEgg();
    }

    private void initializeViews() {
        etAssignment = findViewById(R.id.etAssignment);
        etExam = findViewById(R.id.etExam);
        tvMinWithoutHelp = findViewById(R.id.tvMinWithoutHelp);
        tvMinWithHelp = findViewById(R.id.tvMinWithHelp);
        tvResult = findViewById(R.id.tvResult);
        tvResultMessage = findViewById(R.id.tvResultMessage);
        indicatorSuccess = findViewById(R.id.indicatorSuccess);
        indicatorWarning = findViewById(R.id.indicatorWarning);
        indicatorError = findViewById(R.id.indicatorError);
        cardResult = findViewById(R.id.cardResult);
    }

    private void setupListeners() {
        findViewById(R.id.btnCalculateMin).setOnClickListener(v -> calculateMinimumGrades());
        findViewById(R.id.btnCalculateFinal).setOnClickListener(v -> calculateFinalResult());
    }

    private void setupDeveloperEasterEgg() {
        TextView tvDeveloper = findViewById(R.id.tvDeveloper);
        tvDeveloper.setOnClickListener(v -> {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastDeveloperClickTime > MAX_CLICK_INTERVAL) {
                developerClickCount = 0;
            }
            lastDeveloperClickTime = currentTime;

            if (++developerClickCount >= REQUIRED_CLICKS) {
                showHelloWorldEffect(tvDeveloper);
                developerClickCount = 0;
            }
        });
    }

    private void showHelloWorldEffect(TextView developerView) {
        Toast.makeText(this, "@Mxm_mystery_bot", Toast.LENGTH_LONG).show();

        developerView.animate().rotationBy(360f).setDuration(800).start();

        ObjectAnimator shakeX = ObjectAnimator.ofFloat(developerView, "translationX", 0, 25, -25, 25, -25, 15, -15, 6, -6, 0);
        shakeX.setDuration(500);
        shakeX.start();

        int originalColor = developerView.getCurrentTextColor();
        developerView.setTextColor(Color.parseColor("#FF00FF"));
        developerView.postDelayed(() -> developerView.setTextColor(originalColor), 1000);
    }

    private void calculateMinimumGrades() {
        Double assignmentGrade = parseInput(etAssignment);

        if (assignmentGrade == null) {
            tvMinWithoutHelp.setText("0.00");
            tvMinWithHelp.setText("0.00");
            return;
        }

        if (assignmentGrade < 0 || assignmentGrade > 100) {
            tvMinWithoutHelp.setText("خطأ");
            tvMinWithHelp.setText("خطأ");
            return;
        }

        if (assignmentGrade < 40) {
            tvMinWithoutHelp.setText("لن تتأهل للفحص");
            tvMinWithHelp.setText("لن تتأهل للفحص");
            return;
        }

        double minWithoutHelp = Math.max(40, Math.min(100, ((59.01 - (assignmentGrade * 0.25)) / 0.75) + 0.01));
        double minWithHelp = Math.max(40, Math.min(100, ((57.01 - (assignmentGrade * 0.25)) / 0.75) - 0.01));

        tvMinWithoutHelp.setText(String.format(Locale.US, "%.2f", minWithoutHelp));
        tvMinWithHelp.setText(String.format(Locale.US, "%.2f", minWithHelp));
    }

    private void calculateFinalResult() {
        resetShine(cardResult);

        Double assignmentGrade = parseInput(etAssignment);
        Double examGrade = parseInput(etExam);

        if (assignmentGrade == null || examGrade == null) {
            showResult(0, "أدخل جميع العلامات أولاً");
            return;
        }

        if (assignmentGrade < 0 || assignmentGrade > 100 || examGrade < 0 || examGrade > 100) {
            showResult(0, "العلامات يجب أن تكون بين 0 و 100");
            return;
        }

        // شرط الرسوب إذا كانت علامة الفحص أقل من 40
        if (examGrade < 40) {
            double finalGrade = (assignmentGrade * 0.25) + (examGrade * 0.75);
            showResult(finalGrade, "راسب - علامة الامتحان أقل من 40");
            return;
        }

        double finalGrade = (assignmentGrade * 0.25) + (examGrade * 0.75);
        showResult(finalGrade, getResultMessage(finalGrade));
    }

    private void showResult(double finalGrade, String message) {
        tvResult.setText(String.format(Locale.US, finalGrade < 57.01 && finalGrade >= 57.001 ? "%.3f" : "%.2f", finalGrade));
        tvResultMessage.setText(message);

        resetIndicators();

        if (finalGrade >= 99.01 && finalGrade <= 100) {
            setCardStyle("#2AFFE100", indicatorSuccess, true);
        } else if (finalGrade >= 90) {
            setCardStyle("#2A9112BC", indicatorSuccess, true);
        } else if (finalGrade >= 80) {
            setCardStyle("#2AB6F500", indicatorSuccess, true);
        } else if (finalGrade >= 59.01) {
            setCardStyle("#1A7ADAA5", indicatorSuccess, false);
        } else if (finalGrade >= 57.001) {
            setCardStyle("#1AE1AA36", indicatorWarning, false);
        } else if (finalGrade > 0) {
            setCardStyle("#1A239BA7", indicatorError, false);
        } else {
            cardResult.setCardBackgroundColor(Color.parseColor("#1E1E2E"));
        }
    }

    private void setCardStyle(String colorHex, View activeIndicator, boolean animate) {
        activeIndicator.setAlpha(1f);
        cardResult.setCardBackgroundColor(Color.parseColor(colorHex));
        if (animate) applyShineAnimation(cardResult);
    }

    private void resetIndicators() {
        indicatorSuccess.setAlpha(0.3f);
        indicatorWarning.setAlpha(0.3f);
        indicatorError.setAlpha(0.3f);
    }

    private String getResultMessage(double finalGrade) {
        if (finalGrade >= 99.01 && finalGrade <= 100) return "🌟🌟🌟";
        if (finalGrade >= 90) return "أسطوري معدل ممتاز 🤩";
        if (finalGrade >= 80) return "وحش معدل عالي 😎";
        if (finalGrade >= 60.01) return "مبروك! لقد نجحت 🎉";
        if (finalGrade >= 59.01) return "ال 60 أحلى من 100 🌚";
        if (finalGrade >= 57.001) return "نجاح بمساعدة - أحسنت العمل!";
        if (finalGrade > 0) return "لم تحقق النجاح - حاول مرة أخرى 💪";
        return "أدخل العلامات لحساب النتيجة";
    }

    private void applyShineAnimation(CardView card) {
        ObjectAnimator alphaAnim = ObjectAnimator.ofFloat(card, "alpha", 1.0f, 0.6f, 1.0f);
        alphaAnim.setDuration(1500);
        alphaAnim.setRepeatCount(ObjectAnimator.INFINITE);
        alphaAnim.setRepeatMode(ObjectAnimator.REVERSE);
        card.setTag(R.id.shine_animator_tag, alphaAnim);
        alphaAnim.start();
    }

    private void resetShine(CardView card) {
        card.clearAnimation();
        card.setAlpha(1.0f);
        ObjectAnimator animator = (ObjectAnimator) card.getTag(R.id.shine_animator_tag);
        if (animator != null) {
            animator.cancel();
            card.setTag(R.id.shine_animator_tag, null);
        }
    }

    private Double parseInput(EditText editText) {
        String text = editText.getText().toString().trim();
        if (TextUtils.isEmpty(text)) return null;
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}