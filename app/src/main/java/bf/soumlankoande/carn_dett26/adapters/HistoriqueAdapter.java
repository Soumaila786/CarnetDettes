package bf.soumlankoande.carn_dett26.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import bf.soumlankoande.carn_dett26.R;
import bf.soumlankoande.carn_dett26.models.Historique;

public class HistoriqueAdapter extends RecyclerView.Adapter<HistoriqueAdapter.HistoriqueViewHolder> {

    private List<Historique> historiqueList;
    private HistoriqueActionListener listener;

    public HistoriqueAdapter(List<Historique> historiqueList) {
        this.historiqueList = historiqueList;
    }

    public interface HistoriqueActionListener {
        void onDeleteHistorique(Historique historique);
    }

    public void setListener(HistoriqueActionListener listener) {
        this.listener = listener;
    }

    @Override
    public HistoriqueViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_historique, parent, false);
        return new HistoriqueViewHolder(v);
    }

    @Override
    public void onBindViewHolder(HistoriqueViewHolder holder, int position) {
        Historique historique = historiqueList.get(position);
        holder.tvAction.setText("Action : "+historique.getAction());
        holder.tvDescription.setText("Description : "+historique.getDescription());
        holder.tvDate.setText(historique.getDate());



        holder.imgDelete.setOnClickListener(v -> {
            if(listener != null) listener.onDeleteHistorique(historique);
        });
    }

    @Override
    public int getItemCount() {
        return historiqueList.size();
    }

    public static class HistoriqueViewHolder extends RecyclerView.ViewHolder {
        TextView tvAction, tvDescription, tvDate;
        ImageView imgDelete;

        public HistoriqueViewHolder(View itemView) {
            super(itemView);
            tvAction = itemView.findViewById(R.id.tvAction);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvDate = itemView.findViewById(R.id.tvDate);
            imgDelete = itemView.findViewById(R.id.imgDelete);
        }
    }
}
