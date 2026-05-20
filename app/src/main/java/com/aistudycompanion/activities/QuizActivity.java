package com.aistudycompanion.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.RadioButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.aistudycompanion.databinding.ActivityQuizBinding;
import com.aistudycompanion.models.Quiz;
import java.util.List;

public class QuizActivity extends AppCompatActivity {
    private ActivityQuizBinding binding;
    private List<Quiz.Question> questions;
    private int currentQuestionIndex = 0;
    private int score = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuizBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // In a real app, pass the quiz data via Intent or ViewModel
        // For now, assume we have a list of questions
        // questions = ...;

        binding.btnNext.setOnClickListener(v -> checkAnswer());
    }

    private void displayQuestion() {
        if (currentQuestionIndex < questions.size()) {
            Quiz.Question q = questions.get(currentQuestionIndex);
            binding.tvQuestion.setText(q.getQuestionText());
            binding.rgOptions.removeAllViews();

            for (int i = 0; i < q.options().size(); i++) {
                RadioButton rb = new RadioButton(this);
                rb.setText(q.options().get(i));
                rb.setId(i);
                binding.rgOptions.addView(rb);
            }
        } else {
            showResult();
        }
    }

    private void checkAnswer() {
        int selectedId = binding.rgOptions.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Please select an answer", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedId == questions.get(currentQuestionIndex).getCorrectOptionIndex()) {
            score++;
        }

        currentQuestionIndex++;
        displayQuestion();
    }

    private void showResult() {
        binding.layoutQuiz.setVisibility(View.GONE);
        binding.layoutResult.setVisibility(View.VISIBLE);
        binding.tvScore.setText("Your Score: " + score + "/" + questions.size());
        binding.btnFinish.setOnClickListener(v -> finish());
    }
}
