package com.example.usernavigationandworkingwithmenus.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.ContextMenu;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

/**
 * RecyclerView, ki ob dolgem dotiku na element v kontekstni meni posreduje pozicijo in ID
 * izbranega elementa (ContextMenuInfo). Tako se operacija vedno izvede nad pravilnim elementom.
 */
public class ContextMenuRecyclerView extends RecyclerView {

    public static class RecyclerContextMenuInfo implements ContextMenu.ContextMenuInfo {
        public final int position;
        public final long id;
        public final RecyclerView source;

        RecyclerContextMenuInfo(int position, long id, RecyclerView source) {
            this.position = position;
            this.id = id;
            this.source = source;
        }
    }

    private RecyclerContextMenuInfo menuInfo;

    public ContextMenuRecyclerView(@NonNull Context context) {
        super(context);
    }

    public ContextMenuRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public ContextMenuRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    @Override
    protected ContextMenu.ContextMenuInfo getContextMenuInfo() {
        return menuInfo;
    }

    @Override
    public boolean showContextMenuForChild(View originalView) {
        if (!prepare(originalView)) return false;
        return super.showContextMenuForChild(originalView);
    }

    @Override
    public boolean showContextMenuForChild(View originalView, float x, float y) {
        if (!prepare(originalView)) return false;
        return super.showContextMenuForChild(originalView, x, y);
    }

    private boolean prepare(View originalView) {
        View item = findContainingItemView(originalView);
        Adapter<?> adapter = getAdapter();
        if (item == null || adapter == null) return false;
        int position = getChildAdapterPosition(item);
        if (position == NO_POSITION) return false;
        menuInfo = new RecyclerContextMenuInfo(position, adapter.getItemId(position), this);
        return true;
    }
}
