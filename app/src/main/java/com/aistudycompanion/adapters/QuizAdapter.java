package com.aistudycompanion.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.aistudycompanion.databinding.ItemCourseBinding;
import com.aistudycompanion.models.Quiz;
import java.util.ArrayList;
import java.util.List;

public class QuizAdapter extends RecyclerView.Adapter<QuizAdapter.QuizViewHolder> {
    private List<Quiz> quizzes = new ArrayList<>();
    private OnQuizClickListener listener;

    public interface OnQuizClickListener {
        void onQuizClick(Quiz quiz);
    }

    public void setQuizzes(List<Quiz> quizzes) {
        this.quizzes = quizzes;
        notifyDataSetChanged();
    }

    public void setOnQuizClickListener(OnQuizClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public QuizViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCourseBinding binding = ItemCourseBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new QuizViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull QuizViewHolder holder, int position) {
        holder.bind(quizzes.get(position));
    }

    @Override
    public int getItemCount() {
        return quizzes.size();
    }

    class QuizViewHolder extends RecyclerView.ViewHolder {
        private final ItemCourseBinding binding;

        public QuizViewHolder(ItemCourseBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Quiz quiz) {
            binding.tvCourseTitle.setText(quiz.getTitle());
            binding.tvCourseDesc.setText(quiz.getQuestions().size() + " Questions");
            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onQuizClick(quiz);
            });
        }
    }
}
