package com.example.laborator4_taskindividual;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddMetrouActivity extends AppCompatActivity {
    protected int getLayoutId() {
        return R.layout.activity_activitate_adaugare;
    }
    private ExecutorService executorService = Executors.newSingleThreadExecutor();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(getLayoutId());

        EditText id_ET = findViewById(R.id.id_ET);
        EditText model_ET = findViewById(R.id.model_ET);
        EditText vagoane = findViewById(R.id.vagoane_ET);
        EditText statii = findViewById(R.id.statii_ET);
        Spinner magistrala_SP = findViewById(R.id.magistrala_SP);
        RadioGroup traseu_RG = findViewById(R.id.traseu_RG);
        RatingBar uzura = findViewById(R.id.uzura_RB);
        CheckBox aer = findViewById(R.id.aer_CB);
        CompoundButton accesibil = findViewById(R.id.accesibil_SW);
        Button btnSalveaza = findViewById(R.id.salveaza_BTN);

        Intent it = getIntent();
        if(it.hasExtra("metrou")) {
            Metrou primit = it.getParcelableExtra("metrou");
            if(primit!= null){
                id_ET.setText(String.valueOf(primit.getId()));
                model_ET.setText(primit.getModelLocomotiva());
                vagoane.setText(String.valueOf(primit.getNumarVagoane()));
                statii.setText(String.valueOf(primit.getNumarStatii()));
                selecteazaInSpinner(magistrala_SP,primit.getMagistrala());

                if ("Suprateran".equals(primit.getTipTraseu())) {
                    traseu_RG.check(R.id.suprateran_RB);
                } else if ("Mixt".equals(primit.getTipTraseu())) {
                    traseu_RG.check(R.id.mixt_RB);
                } else {
                    traseu_RG.check(R.id.subteran_RB);
                }
                uzura.setRating(primit.getGradUzura());
                aer.setChecked(primit.isAerConditionat());
                accesibil.setChecked(primit.isAccesibilDizabilitati());

                id_ET.setEnabled(false);

                btnSalveaza.setText(R.string.salveaza_modificarile);
            }
        }

        btnSalveaza.setOnClickListener(v -> {
            String idText = id_ET.getText().toString().trim();
            String model = model_ET.getText().toString().trim();
            String vagoaneText = vagoane.getText().toString().trim();
            String statiiText = statii.getText().toString().trim();

            if (idText.isEmpty() || model.isEmpty() || vagoaneText.isEmpty() || statiiText.isEmpty()) {
                Toast.makeText(this, "Completeaza toate campurile!", Toast.LENGTH_SHORT).show();
                return;
            }

            int id, nrVagoane, nrStatii;
            try {
                id = Integer.parseInt(idText);
                nrVagoane = Integer.parseInt(vagoaneText);
                nrStatii = Integer.parseInt(statiiText);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Valori numerice invalide!", Toast.LENGTH_SHORT).show();
                return;
            }

            String magistrala = magistrala_SP.getSelectedItem().toString();

            String traseu;
            int idSelectat = traseu_RG.getCheckedRadioButtonId();
            if (idSelectat == R.id.suprateran_RB) traseu = "Suprateran";
            else if (idSelectat == R.id.mixt_RB) traseu = "Mixt";
            else traseu = "Subteran";

            Metrou metrou = new Metrou(id, model, nrVagoane, nrStatii, magistrala, traseu,
                    uzura.getRating(), accesibil.isChecked(), aer.isChecked());

            executorService.execute(() -> {
                MetrouDAO dao = MetrouDatabase.getInstance(getApplicationContext()).getMetrouDAO();

                if (it.hasExtra("metrou")) {
                    dao.update(metrou);
                } else {
                    if (dao.getMetrouById(metrou.getId()) != null) {
                        runOnUiThread(() -> Toast.makeText(AddMetrouActivity.this,
                                "Exista deja un metrou cu acest ID!", Toast.LENGTH_SHORT).show());
                        return;
                    }
                    dao.insertMetrou(metrou);
                }

                salveazaInFisier(metrou);

                runOnUiThread(() -> {
                    Toast.makeText(AddMetrouActivity.this, "Salvat in baza de date!", Toast.LENGTH_SHORT).show();
                    Bundle bundle = new Bundle();
                    bundle.putParcelable("metrou", metrou);

                    Intent intent = new Intent();
                    intent.putExtras(bundle);
                    setResult(RESULT_OK, intent);
                    finish();
                });
            });
        });
    }

    private void salveazaInFisier(Metrou metrou) {
        try {
            FileOutputStream fos;
            fos = openFileOutput("fisier", MODE_PRIVATE);
            fos.write((
                    "Metrou Id: " + metrou.getId() +
                            "\n\t Model Locomotiva: " + metrou.getModelLocomotiva() +
                            "\n\t Numar Vagoane: " + metrou.getNumarVagoane() +
                            "\n\t Numar Statii: " + metrou.getNumarStatii() +
                            "\n\t Magistrala: " + metrou.getMagistrala() +
                            "\n\t Tip Traseu: " + metrou.getTipTraseu() +
                            "\n\t Grad de Uzura: " + metrou.getGradUzura() + " /5" +
                            "\n\t Accesibil persoanelor cu dizabilitati: " + (metrou.isAccesibilDizabilitati() ? "Da" : "Nu") +
                            "\n\t Aer Conditionat: " + (metrou.isAerConditionat() ? "Da" : "Nu") + "\n"
            ).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            fos.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void selecteazaInSpinner(Spinner spinner,String valoare){
        for (int i = 0; i < spinner.getAdapter().getCount(); i++) {
            if(spinner.getAdapter().getItem(i).toString().equals(valoare)){
                spinner.setSelection(i);
                return;
            }

        }
    }
}

