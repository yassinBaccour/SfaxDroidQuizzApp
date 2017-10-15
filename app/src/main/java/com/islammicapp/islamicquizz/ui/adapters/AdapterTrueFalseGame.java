package com.islammicapp.islamicquizz.ui.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.islammicapp.islamicquizz.R;
import com.islammicapp.islamicquizz.beans.QuestionReponse;
import com.islammicapp.islamicquizz.ui.activity.HomeActivity;

import java.util.ArrayList;

@SuppressLint("ResourceAsColor")
public class AdapterTrueFalseGame extends ArrayAdapter<QuestionReponse> {

    private final Handler mHandler = new Handler();
    private Context appContext = null;
	private LayoutInflater layoutInflater;
    private ArrayList<QuestionReponse> objects = new ArrayList<>();

	public AdapterTrueFalseGame(Context context, int resource,
                                ArrayList<QuestionReponse> objects) {
        super(context, resource, objects);
		this.appContext = context;
		this.layoutInflater = (LayoutInflater) this.appContext
				.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		this.objects = objects;
	}

	@Override
	public View getView(int position, View convertView, ViewGroup parent) {
		ViewHolder viewHolder;
        final QuestionReponse tempItemList = getItem(position);
        if (convertView == null) {
			convertView = layoutInflater.inflate(R.layout.colonne_true_false,
					parent, false);
			viewHolder = new ViewHolder();
			viewHolder.question = (TextView) convertView
					.findViewById(R.id.txtQuestion);
			viewHolder.btnTrue = (Button) convertView
					.findViewById(R.id.btnOpt1);
			viewHolder.btnFalse = (Button) convertView
					.findViewById(R.id.btnOpt2);
			viewHolder.lt = (LinearLayout) convertView
					.findViewById(R.id.layout_tr);
			convertView.setTag(viewHolder);
		} else {
			viewHolder = (ViewHolder) convertView.getTag();
		}
        viewHolder.question.setText(tempItemList.getQuestion());
        viewHolder.btnTrue.setBackgroundResource(R.drawable.button_true);
		viewHolder.btnFalse.setBackgroundResource(R.drawable.button_false);
		viewHolder.btnTrue.setOnClickListener(new PopupClickListener(
				tempItemList, "true", viewHolder.lt));
		viewHolder.btnFalse.setOnClickListener(new PopupClickListener(
				tempItemList, "false", viewHolder.lt));
		return convertView;
	}

	private class ViewHolder {
		Button btnTrue;
		Button btnFalse;
		TextView question;
		LinearLayout lt;
	}

	public class MyRunnable implements Runnable {
        private QuestionReponse data;
        private LinearLayout containerButton;

        public MyRunnable(QuestionReponse _data, LinearLayout _qBtn) {
            this.data = _data;
			this.containerButton = _qBtn;
		}

		public void run() {
			//this.containerButton.setBackgroundColor(R.color.text_color);
			objects.remove(this.data);
			notifyDataSetChanged();
		}
	}

	private class PopupClickListener implements OnClickListener {
		String txt;
		LinearLayout LayoutContainer;
        private QuestionReponse call;

        public PopupClickListener(QuestionReponse call, String txt,
                                  LinearLayout BtnCorrect) {
			this.call = call;
			this.txt = txt;
			this.LayoutContainer = BtnCorrect;
		}

		@SuppressLint("ResourceAsColor")
		@Override
		public void onClick(View view) {
			MyRunnable obj;
            if (!this.call.getReponseCorrecte().replace("\n", "").trim().
                    equalsIgnoreCase(txt.replace("\n", "").trim())) {
				((HomeActivity) appContext).SetFalse();
				obj = new MyRunnable(this.call, this.LayoutContainer);
			} else {
				((HomeActivity) appContext).SetCorrect();
				obj = new MyRunnable(this.call, this.LayoutContainer);
			}
			mHandler.postDelayed(obj, 2 * 100);
		}
	}
}
