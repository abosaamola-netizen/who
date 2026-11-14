package com.example.hackedcampus;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Screen 11 - Level 4: Stop the Hacker.
 * A) read the server logs and select the hacked server (LAB-4, found in level 3)
 * B) drag and drop the security actions into the correct order.
 */
public class Level4Activity extends BaseActivity {

    private static final String[][] LOGS = {
            {"LIB-1", "10.10.5.12", "normal"},
            {"LAB-4", "10.10.5.89", "alert"},
            {"ADM-2", "10.10.5.33", "normal"},
    };

    private Spinner spServer;
    private ActionAdapter adapter;
    private List<String> correctOrder;
    private int mistakes = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level4);
        lockBackButton();
        bindTopBar(4);

        buildLogTable();
        setupServerSpinner();
        setupActionList();

        findViewById(R.id.btnSubmit).setOnClickListener(v -> submit());
    }

    // ---------------------------------------------------------------- logs

    private void buildLogTable() {
        LinearLayout container = findViewById(R.id.logContainer);
        addLogRow(container, getString(R.string.log_server), getString(R.string.log_ip),
                getString(R.string.log_activity), true, false);
        for (String[] log : LOGS) {
            boolean alert = log[2].equals("alert");
            String activity = getString(alert ? R.string.log_alert : R.string.log_normal);
            addLogRow(container, log[0], log[1], activity, false, alert);
        }
    }

    private void addLogRow(LinearLayout parent, String server, String ip, String activity,
                           boolean header, boolean alert) {
        View row = getLayoutInflater().inflate(R.layout.item_log_row, parent, false);
        TextView tvServer = row.findViewById(R.id.tvLogServer);
        TextView tvIp = row.findViewById(R.id.tvLogIp);
        TextView tvActivity = row.findViewById(R.id.tvLogActivity);
        tvServer.setText(server);
        tvIp.setText(ip);
        tvActivity.setText(activity);

        if (header) {
            int cyan = ContextCompat.getColor(this, R.color.neon_cyan);
            for (TextView tv : new TextView[]{tvServer, tvIp, tvActivity}) {
                tv.setTextColor(cyan);
                tv.setTypeface(tv.getTypeface(), android.graphics.Typeface.BOLD);
            }
        }
        if (alert) {
            row.setBackgroundResource(R.drawable.bg_log_alert);
            tvActivity.setTextColor(ContextCompat.getColor(this, R.color.red));
        }
        parent.addView(row);
    }

    // ------------------------------------------------------ server spinner

    private void setupServerSpinner() {
        spServer = findViewById(R.id.spServer);
        List<String> servers = new ArrayList<>();
        servers.add(getString(R.string.l4_select_hint));
        for (String[] log : LOGS) {
            servers.add(log[0]);
        }
        ArrayAdapter<String> spinnerAdapter =
                new ArrayAdapter<>(this, R.layout.spinner_item, servers);
        spinnerAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spServer.setAdapter(spinnerAdapter);
    }

    // ------------------------------------------------- drag and drop list

    private void setupActionList() {
        correctOrder = Arrays.asList(
                getString(R.string.l4_action_isolate),
                getString(R.string.l4_action_block),
                getString(R.string.l4_action_scan),
                getString(R.string.l4_action_restore));

        // Start from a shuffled order (never the solved one).
        List<String> shuffled = new ArrayList<>(correctOrder);
        do {
            Collections.shuffle(shuffled);
        } while (shuffled.equals(correctOrder));

        adapter = new ActionAdapter(shuffled);
        RecyclerView rv = findViewById(R.id.rvActions);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        ItemTouchHelper helper = new ItemTouchHelper(
                new ItemTouchHelper.SimpleCallback(ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0) {
                    @Override
                    public boolean onMove(@NonNull RecyclerView recyclerView,
                                          @NonNull RecyclerView.ViewHolder from,
                                          @NonNull RecyclerView.ViewHolder to) {
                        int a = from.getBindingAdapterPosition();
                        int b = to.getBindingAdapterPosition();
                        if (a == RecyclerView.NO_POSITION || b == RecyclerView.NO_POSITION) {
                            return false;
                        }
                        Collections.swap(adapter.items, a, b);
                        adapter.notifyItemMoved(a, b);
                        return true;
                    }

                    @Override
                    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                        // swiping is disabled
                    }

                    @Override
                    public void onSelectedChanged(RecyclerView.ViewHolder viewHolder, int actionState) {
                        super.onSelectedChanged(viewHolder, actionState);
                        if (viewHolder != null && actionState == ItemTouchHelper.ACTION_STATE_DRAG) {
                            viewHolder.itemView.setAlpha(0.8f);
                        }
                    }

                    @Override
                    public void clearView(@NonNull RecyclerView recyclerView,
                                          @NonNull RecyclerView.ViewHolder viewHolder) {
                        super.clearView(recyclerView, viewHolder);
                        viewHolder.itemView.setAlpha(1f);
                    }
                });
        helper.attachToRecyclerView(rv);
        adapter.touchHelper = helper;
    }

    // -------------------------------------------------------------- submit

    private void submit() {
        int position = spServer.getSelectedItemPosition();
        if (position <= 0) {
            Toast.makeText(this, R.string.l4_need_server, Toast.LENGTH_SHORT).show();
            return;
        }

        String chosenServer = LOGS[position - 1][0];
        boolean serverOk = chosenServer.equals(GameState.TARGET_SERVER);
        boolean orderOk = adapter.items.equals(correctOrder);

        if (serverOk && orderOk) {
            GameState.awardLevel(mistakes);
            GameState.stopTimer();
            ResultActivity.start(this, ResultActivity.TYPE_HACKER);
            finish();
        } else {
            mistakes++;
            int message = serverOk ? R.string.l4_wrong_order : R.string.l4_wrong_server;
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        }
    }

    // ------------------------------------------------------------- adapter

    private static class ActionAdapter extends RecyclerView.Adapter<ActionAdapter.Holder> {

        final List<String> items;
        ItemTouchHelper touchHelper;

        ActionAdapter(List<String> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_action, parent, false);
            return new Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull final Holder holder, int position) {
            holder.text.setText(items.get(position));
            // Touching the handle starts a drag; a long press on the row works too.
            holder.handle.setOnTouchListener((v, event) -> {
                if (event.getAction() == MotionEvent.ACTION_DOWN && touchHelper != null) {
                    v.getParent().requestDisallowInterceptTouchEvent(true);
                    touchHelper.startDrag(holder);
                }
                return false;
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class Holder extends RecyclerView.ViewHolder {
            final TextView text;
            final TextView handle;

            Holder(@NonNull View itemView) {
                super(itemView);
                text = itemView.findViewById(R.id.tvActionText);
                handle = itemView.findViewById(R.id.tvDragHandle);
            }
        }
    }
}
