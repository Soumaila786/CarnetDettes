package bf.soumlankoande.carn_dett26.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import bf.soumlankoande.carn_dett26.R;
import bf.soumlankoande.carn_dett26.models.dette.Dette;
import bf.soumlankoande.carn_dett26.models.Client;

public class DetteAdapter extends RecyclerView.Adapter<DetteAdapter.ViewHolder> {

    private Context context;
    private List<Dette> dettes;
    private List<Client> clientsList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onViewClick(Dette dette);
        void onDeleteClick(Dette dette);
        void onPayClick(Dette dette);
    }

    public DetteAdapter(Context context, List<Dette> dettes, List<Client> clientsList,OnItemClickListener listener) {
        this.context = context;
        this.dettes = dettes;
        this.clientsList = clientsList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_dette, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Dette dette = dettes.get(position);
        String clientNom = getClientNameById(dette.getClient_id());

        holder.txtClient.setText("Dette : " + clientNom);
        holder.txtMontant.setText("Montant : " + dette.getMontant() + " FCFA");
        holder.txtSolde.setText("Solde : " + dette.getSolde() + " FCFA");
        holder.txtDate.setText("Date : " + dette.getDate_dette());

        //  Couleur du solde
        if (dette.getSolde() <= 0) {
            holder.txtSolde.setTextColor(ContextCompat.getColor(context, R.color.colorSoldePaye));
        } else if(dette.getSolde() == dette.getMontant()){
            holder.txtSolde.setTextColor(ContextCompat.getColor(context, R.color.colorSoldePartiel));
        }else {
            holder.txtSolde.setTextColor(ContextCompat.getColor(context, R.color.colorSoldeRestant));
        }

        //  Masquer le bouton si la dette est réglée
        holder.btnPayer.setVisibility(dette.getSolde() <= 0 ? View.GONE : View.VISIBLE);

        holder.btnView.setOnClickListener(v -> listener.onViewClick(dette));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(dette));
        holder.btnPayer.setOnClickListener(v -> listener.onPayClick(dette));
    }


    @Override
    public int getItemCount() { return dettes.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtClient, txtMontant, txtSolde, txtDate;
        ImageButton btnView, btnDelete;
        Button btnPayer;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtClient = itemView.findViewById(R.id.txtClient);
            txtMontant = itemView.findViewById(R.id.txtMontant);
            txtSolde = itemView.findViewById(R.id.txtSolde);
            txtDate = itemView.findViewById(R.id.txtDate);
            btnView = itemView.findViewById(R.id.btnView);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnPayer = itemView.findViewById(R.id.btnPayer);
        }
    }

    public void updateList(List<Dette> newDettes) {
        dettes = newDettes;
        notifyDataSetChanged();
    }

    private String getClientNameById(String clientId) {
        for (Client c : clientsList) {
            if (c.getId().equals(clientId)) {
                return c.getNom();
            }
        }
        return "Inconnu"; // si pas trouvé
    }


}
