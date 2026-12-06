package com.example.usernavigationandworkingwithmenus;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import com.example.usernavigationandworkingwithmenus.data.Product;
import com.example.usernavigationandworkingwithmenus.data.ProductRepository;
import com.example.usernavigationandworkingwithmenus.util.CatalogState;
import com.example.usernavigationandworkingwithmenus.util.ProductActions;
import com.example.usernavigationandworkingwithmenus.util.ProductVisuals;
import com.example.usernavigationandworkingwithmenus.util.WindowInsetsHelper;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Obrazec za dodajanje (FAB / meni) in urejanje (Uredi) izdelka.
 */
public class EditProductActivity extends BaseActivity {

    private static final String EXTRA_ID = "extra_product_id";
    private static final String EXTRA_CATEGORY = "extra_category";

    private TextInputLayout tilTitle, tilBrand, tilPrice, tilShort, tilLong;
    private TextInputEditText etTitle, etBrand, etPrice, etShort, etLong;
    private Spinner spCategory, spType, spColor;
    private RadioGroup rgGender;
    private RatingBar ratingBar;
    private MaterialSwitch swFeatured;
    private View previewBox;
    private ImageView previewIcon;
    private TextView previewTitle;

    @Nullable
    private Product editing;

    /**
     * @param productId ID izdelka za urejanje ali -1 za nov izdelek
     * @param category  privzeta kategorija novega izdelka ali -1
     */
    public static Intent newIntent(Context context, long productId, int category) {
        return new Intent(context, EditProductActivity.class)
                .putExtra(EXTRA_ID, productId)
                .putExtra(EXTRA_CATEGORY, category);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_product);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setupToolbar(toolbar, true);
        WindowInsetsHelper.apply(findViewById(R.id.coordinator), findViewById(R.id.app_bar));

        bindViews();
        setupSpinners();

        long id = getIntent().getLongExtra(EXTRA_ID, -1);
        if (id > 0) {
            editing = ProductRepository.get(this).getById(id);
            if (editing == null) {
                Toast.makeText(this, R.string.msg_product_missing, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
        }
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(editing != null ? R.string.title_edit_product : R.string.title_new_product);
        }
        if (savedInstanceState == null) {
            if (editing != null) {
                fillForm(editing);
            } else {
                int category = getIntent().getIntExtra(EXTRA_CATEGORY, -1);
                if (category < 0) category = 0;
                spCategory.setSelection(category);
                spType.setSelection(defaultTypeFor(category));
                rgGender.check(R.id.rb_unisex);
                ratingBar.setRating(4f);
            }
        }

        findViewById(R.id.btn_save).setOnClickListener(v -> save());
        findViewById(R.id.btn_cancel).setOnClickListener(v -> finish());
        updatePreview();
    }

    private void bindViews() {
        tilTitle = findViewById(R.id.til_title);
        tilBrand = findViewById(R.id.til_brand);
        tilPrice = findViewById(R.id.til_price);
        tilShort = findViewById(R.id.til_short);
        tilLong = findViewById(R.id.til_long);
        etTitle = findViewById(R.id.et_title);
        etBrand = findViewById(R.id.et_brand);
        etPrice = findViewById(R.id.et_price);
        etShort = findViewById(R.id.et_short);
        etLong = findViewById(R.id.et_long);
        spCategory = findViewById(R.id.sp_category);
        spType = findViewById(R.id.sp_type);
        spColor = findViewById(R.id.sp_color);
        rgGender = findViewById(R.id.rg_gender);
        ratingBar = findViewById(R.id.rating_bar);
        swFeatured = findViewById(R.id.sw_featured);
        previewBox = findViewById(R.id.preview_box);
        previewIcon = findViewById(R.id.preview_icon);
        previewTitle = findViewById(R.id.preview_title);

        etTitle.addTextChangedListener(new SimpleWatcher(() -> {
            tilTitle.setError(null);
            updatePreview();
        }));
        etBrand.addTextChangedListener(new SimpleWatcher(() -> tilBrand.setError(null)));
        etPrice.addTextChangedListener(new SimpleWatcher(() -> tilPrice.setError(null)));
        etShort.addTextChangedListener(new SimpleWatcher(() -> tilShort.setError(null)));
    }

    private void setupSpinners() {
        spCategory.setAdapter(adapterFor(R.array.categories));
        spType.setAdapter(adapterFor(R.array.product_types));
        spColor.setAdapter(adapterFor(R.array.product_colors));

        AdapterView.OnItemSelectedListener l = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updatePreview();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
        spType.setOnItemSelectedListener(l);
        spColor.setOnItemSelectedListener(l);
    }

    private ArrayAdapter<CharSequence> adapterFor(int arrayRes) {
        ArrayAdapter<CharSequence> a = ArrayAdapter.createFromResource(this, arrayRes,
                android.R.layout.simple_spinner_item);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return a;
    }

    private int defaultTypeFor(int category) {
        if (category == Product.CAT_CLOTHES) return Product.TYPE_TSHIRT;
        if (category == Product.CAT_ACCESSORIES) return Product.TYPE_WATCH;
        return Product.TYPE_SNEAKER;
    }

    private void fillForm(Product p) {
        etTitle.setText(p.title);
        etBrand.setText(p.brand);
        etPrice.setText(String.format(java.util.Locale.ROOT, "%.2f", p.price).replace('.', ','));
        etShort.setText(p.shortDescription);
        etLong.setText(p.longDescription);
        spCategory.setSelection(p.category);
        spType.setSelection(p.type);
        spColor.setSelection(p.colorIndex);
        if (p.gender == Product.GENDER_MEN) {
            rgGender.check(R.id.rb_men);
        } else if (p.gender == Product.GENDER_WOMEN) {
            rgGender.check(R.id.rb_women);
        } else {
            rgGender.check(R.id.rb_unisex);
        }
        ratingBar.setRating(p.rating);
        swFeatured.setChecked(p.featured);
    }

    private void updatePreview() {
        int color = Math.max(0, spColor.getSelectedItemPosition());
        int type = Math.max(0, spType.getSelectedItemPosition());
        ProductVisuals.bind(previewBox, previewIcon, color, type, 16f);
        String t = text(etTitle);
        previewTitle.setText(t.isEmpty() ? getString(R.string.preview_placeholder) : t);
    }

    private static String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    /** Preveri obvezna polja in shrani izdelek v podatkovno zbirko. */
    private void save() {
        boolean valid = true;
        String title = text(etTitle);
        String brand = text(etBrand);
        String priceText = text(etPrice).replace(',', '.').replace("€", "").trim();
        String shortDesc = text(etShort);
        String longDesc = text(etLong);

        if (TextUtils.isEmpty(title)) {
            tilTitle.setError(getString(R.string.error_required));
            valid = false;
        } else if (title.length() < 3) {
            tilTitle.setError(getString(R.string.error_title_short));
            valid = false;
        }
        if (TextUtils.isEmpty(brand)) {
            tilBrand.setError(getString(R.string.error_required));
            valid = false;
        }
        double price = -1;
        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException ignored) {
        }
        if (TextUtils.isEmpty(priceText)) {
            tilPrice.setError(getString(R.string.error_required));
            valid = false;
        } else if (price <= 0 || price > 100000) {
            tilPrice.setError(getString(R.string.error_price));
            valid = false;
        }
        if (TextUtils.isEmpty(shortDesc)) {
            tilShort.setError(getString(R.string.error_required));
            valid = false;
        }
        if (!valid) {
            Snackbar.make(ProductActions.snackbarRoot(this), R.string.msg_form_invalid, Snackbar.LENGTH_LONG).show();
            return;
        }

        Product p = editing != null ? editing : new Product();
        p.title = title;
        p.brand = brand;
        p.price = Math.round(price * 100.0) / 100.0;
        p.shortDescription = shortDesc;
        p.longDescription = longDesc;
        p.category = spCategory.getSelectedItemPosition();
        p.type = spType.getSelectedItemPosition();
        p.colorIndex = spColor.getSelectedItemPosition();
        int checked = rgGender.getCheckedRadioButtonId();
        p.gender = checked == R.id.rb_men ? Product.GENDER_MEN
                : checked == R.id.rb_women ? Product.GENDER_WOMEN : Product.GENDER_UNISEX;
        p.rating = ratingBar.getRating();
        p.featured = swFeatured.isChecked();

        ProductRepository repo = ProductRepository.get(this);
        if (editing != null) {
            repo.update(p);
            Toast.makeText(this, R.string.msg_saved, Toast.LENGTH_SHORT).show();
        } else {
            repo.insert(p);
            Toast.makeText(this, R.string.msg_added, Toast.LENGTH_SHORT).show();
        }
        CatalogState.notifyChanged(); // osveži vse prikaze
        setResult(RESULT_OK);
        finish();
    }

    /** Obrazec je "modalen" zaslon: Up deluje kot preklic in vrne uporabnika tja, od koder je prišel. */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private static class SimpleWatcher implements TextWatcher {
        private final Runnable onChange;

        SimpleWatcher(Runnable onChange) {
            this.onChange = onChange;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            onChange.run();
        }
    }
}
