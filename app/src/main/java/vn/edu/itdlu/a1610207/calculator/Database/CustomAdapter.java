package vn.edu.itdlu.a1610207.calculator.Database;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

import vn.edu.itdlu.a1610207.calculator.R;

public class CustomAdapter extends BaseAdapter {
    private final List<Calculation> list;

    public CustomAdapter(Context context, List<Calculation> list) {
        this.list = list;
    }

    @Override
    public int getCount() {
        return list.size();
    }

    @Override
    public Object getItem(int position) {
        return list.get(position);
    }

    @Override
    public long getItemId(int position) {
        return list.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.list_item_history, parent, false);
            holder = new ViewHolder();
            holder.exp = convertView.findViewById(R.id.tv_item_exp);
            holder.result = convertView.findViewById(R.id.tv_item_result);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        Calculation item = list.get(position);
        holder.exp.setText(item.getExpression());
        holder.result.setText(item.getResult());
        return convertView;
    }

    private static class ViewHolder {
        TextView exp;
        TextView result;
    }
}
