package com.example.hackedcampus;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

/** Screen 14: players ranked by score; equal scores are ranked by the faster time. */
public class LeaderboardActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        List<LeaderboardStore.Entry> entries = LeaderboardStore.getAll(this);

        RecyclerView rv = findViewById(R.id.rvLeaderboard);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(new LeaderAdapter(entries));
        findViewById(R.id.tvEmpty).setVisibility(entries.isEmpty() ? View.VISIBLE : View.GONE);

        findViewById(R.id.btnMainMenu).setOnClickListener(v -> {
            Intent intent = new Intent(this, SplashActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private static class LeaderAdapter extends RecyclerView.Adapter<LeaderAdapter.Holder> {

        private final List<LeaderboardStore.Entry> entries;

        LeaderAdapter(List<LeaderboardStore.Entry> entries) {
            this.entries = entries;
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_leader_row, parent, false);
            return new Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            LeaderboardStore.Entry entry = entries.get(position);

            // Rank badge: crown for 1st, blue circle for 2nd, orange circle for 3rd.
            switch (position) {
                case 0:
                    holder.rank.setText("👑");
                    holder.rank.setBackground(null);
                    break;
                case 1:
                    holder.rank.setText("2");
                    holder.rank.setBackgroundResource(R.drawable.bg_rank_2);
                    break;
                case 2:
                    holder.rank.setText("3");
                    holder.rank.setBackgroundResource(R.drawable.bg_rank_3);
                    break;
                default:
                    holder.rank.setText(String.format(Locale.US, "%d", position + 1));
                    holder.rank.setBackground(null);
                    break;
            }

            holder.name.setText(entry.name);
            holder.score.setText(String.format(Locale.US, "%d", entry.score));
            holder.time.setText(GameState.formatTime(entry.timeMillis, ":"));

            // Highlight the row of the player who just finished.
            boolean isMe = entry.id == GameState.lastEntryId;
            holder.itemView.setBackgroundResource(isMe ? R.drawable.bg_row_me : R.drawable.bg_row);
        }

        @Override
        public int getItemCount() {
            return entries.size();
        }

        static class Holder extends RecyclerView.ViewHolder {
            final TextView rank;
            final TextView name;
            final TextView score;
            final TextView time;

            Holder(@NonNull View itemView) {
                super(itemView);
                rank = itemView.findViewById(R.id.tvRank);
                name = itemView.findViewById(R.id.tvLbName);
                score = itemView.findViewById(R.id.tvLbScore);
                time = itemView.findViewById(R.id.tvLbTime);
            }
        }
    }
}
