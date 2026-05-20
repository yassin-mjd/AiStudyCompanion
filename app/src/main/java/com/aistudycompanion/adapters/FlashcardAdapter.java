package com.aistudycompanion.adapters;

import android.animation.Animator;
import android.animation.AnimatorInflater;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.aistudycompanion.R;
import com.aistudycompanion.databinding.ItemFlashcardBinding;
import com.aistudycompanion.models.Flashcard;
import java.util.ArrayList;
import java.util.List;

public class FlashcardAdapter extends RecyclerView.Adapter<FlashcardAdapter.FlashcardViewHolder> {
    private List<Flashcard> flashcards = new ArrayList<>();

    public void setFlashcards(List<Flashcard> flashcards) {
        this.flashcards = flashcards;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FlashcardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFlashcardBinding binding = ItemFlashcardBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new FlashcardViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull FlashcardViewHolder holder, int position) {
        holder.bind(flashcards.get(position));
    }

    @Override
    public int getItemCount() {
        return flashcards.size();
    }

    static class FlashcardViewHolder extends RecyclerView.ViewHolder {
        private final ItemFlashcardBinding binding;
        private boolean isFront = true;

        public FlashcardViewHolder(ItemFlashcardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Flashcard flashcard) {
            binding.tvQuestion.setText(flashcard.getQuestion());
            binding.tvAnswer.setText(flashcard.getAnswer());
            binding.layoutFront.setVisibility(View.VISIBLE);
            binding.layoutBack.setVisibility(View.INVISIBLE);
            isFront = true;

            binding.cardView.setOnClickListener(v -> flipCard());
        }

        private void flipCard() {
            View front = binding.layoutFront;
            View back = binding.layoutBack;

            float scale = itemView.getContext().getResources().getDisplayMetrics().density;
            itemView.setCameraDistance(8000 * scale);

            if (isFront) {
                front.animate().rotationY(90).setDuration(250).withEndAction(() -> {
                    front.setVisibility(View.INVISIBLE);
                    back.setVisibility(View.VISIBLE);
                    back.setRotationY(-90);
                    back.animate().rotationY(0).setDuration(250).start();
                }).start();
            } else {
                back.animate().rotationY(-90).setDuration(250).withEndAction(() -> {
                    back.setVisibility(View.INVISIBLE);
                    front.setVisibility(View.VISIBLE);
                    front.setRotationY(90);
                    front.animate().rotationY(0).setDuration(250).start();
                }).start();
            }
            isFront = !isFront;
        }
    }
}
