package com.example.usernavigationandworkingwithmenus.util;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.usernavigationandworkingwithmenus.EditProductActivity;
import com.example.usernavigationandworkingwithmenus.R;
import com.example.usernavigationandworkingwithmenus.data.Product;
import com.example.usernavigationandworkingwithmenus.data.ProductRepository;
import com.google.android.material.snackbar.Snackbar;

/**
 * Operacije nad izbranim izdelkom (kontekstni meni, meni podrobnosti, gumbi).
 */
public final class ProductActions {

    private ProductActions() {
    }

    /** Ustvari kontekstni meni iz res/menu/context_menu.xml z razredom MenuInflater. */
    public static void inflateContextMenu(Activity activity, ContextMenu menu, Product p) {
        activity.getMenuInflater().inflate(R.menu.context_menu, menu);
        menu.setHeaderTitle(p.title);
        MenuItem fav = menu.findItem(R.id.ctx_favorite);
        if (fav != null) {
            fav.setTitle(p.favorite ? R.string.action_unfavorite : R.string.action_favorite);
        }
    }

    /**
     * Izvede izbrano možnost kontekstnega menija nad izdelkom z danim ID-jem.
     *
     * @return true, če je bila možnost obravnavana
     */
    public static boolean handleContextItem(Activity activity, int itemId, long productId,
                                            @Nullable Runnable onDeleted) {
        Product p = ProductRepository.get(activity).getById(productId);
        if (p == null) {
            Toast.makeText(activity, R.string.msg_product_missing, Toast.LENGTH_SHORT).show();
            return true;
        }
        if (itemId == R.id.ctx_edit) {
            openEditor(activity, p.id);
        } else if (itemId == R.id.ctx_share) {
            share(activity, p);
        } else if (itemId == R.id.ctx_delete) {
            confirmDelete(activity, p, onDeleted);
        } else if (itemId == R.id.ctx_favorite) {
            toggleFavorite(activity, p);
        } else if (itemId == R.id.ctx_copy) {
            copy(activity, p);
        } else {
            return false;
        }
        return true;
    }

    public static void openEditor(Activity activity, long productId) {
        activity.startActivity(EditProductActivity.newIntent(activity, productId, -1));
    }

    /** Deljenje z implicitnim Intentom ACTION_SEND. */
    public static void share(Context c, Product p) {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, p.title);
        send.putExtra(Intent.EXTRA_TEXT, c.getString(R.string.share_product_text,
                p.title, p.brand, Formatters.price(p.price), p.shortDescription));
        c.startActivity(Intent.createChooser(send, c.getString(R.string.share_chooser_title)));
    }

    /** Kopiranje naslova in opisa v sistemsko odložišče (ClipboardManager). */
    public static void copy(Context c, Product p) {
        ClipboardManager cm = (ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText(c.getString(R.string.clip_label),
                    p.title + " – " + p.shortDescription));
            Toast.makeText(c, R.string.msg_copied, Toast.LENGTH_SHORT).show();
        }
    }

    public static void toggleFavorite(Activity activity, Product p) {
        final ProductRepository repo = ProductRepository.get(activity);
        final boolean newValue = !p.favorite;
        repo.setFavorite(p.id, newValue);
        p.favorite = newValue;
        CatalogState.notifyChanged();
        Snackbar.make(snackbarRoot(activity),
                        newValue ? R.string.msg_favorite_added : R.string.msg_favorite_removed,
                        Snackbar.LENGTH_SHORT)
                .setAction(R.string.action_undo, v -> {
                    repo.setFavorite(p.id, !newValue);
                    p.favorite = !newValue;
                    CatalogState.notifyChanged();
                })
                .show();
    }

    /** Potrditveno okno (AlertDialog.Builder) pred brisanjem. */
    public static void confirmDelete(Activity activity, Product p, @Nullable Runnable onDeleted) {
        new AlertDialog.Builder(activity)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(activity.getString(R.string.dialog_delete_message, p.title))
                .setPositiveButton(R.string.action_delete_confirm, (dialog, which) -> {
                    boolean ok = ProductRepository.get(activity).delete(p.id);
                    if (ok) {
                        Toast.makeText(activity, R.string.msg_deleted, Toast.LENGTH_SHORT).show();
                        CatalogState.notifyChanged();
                        if (onDeleted != null) onDeleted.run();
                    } else {
                        Toast.makeText(activity, R.string.msg_delete_failed, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.action_cancel, (dialog, which) -> {
                    dialog.dismiss();
                    Toast.makeText(activity, R.string.msg_delete_cancelled, Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    public static void shareApp(Context c) {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, c.getString(R.string.app_name));
        send.putExtra(Intent.EXTRA_TEXT, c.getString(R.string.share_app_text));
        c.startActivity(Intent.createChooser(send, c.getString(R.string.share_chooser_title)));
    }

    public static View snackbarRoot(Activity activity) {
        View v = activity.findViewById(R.id.coordinator);
        return v != null ? v : activity.findViewById(android.R.id.content);
    }
}
