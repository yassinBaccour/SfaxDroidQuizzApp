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
import android.widget.TextView;

import com.islammicapp.islamicquizz.R;
import com.islammicapp.islamicquizz.beans.QuestionReponse;
import com.islammicapp.islamicquizz.ui.activity.VsTimeQuranActivity;

import java.util.ArrayList;

public class AdapterListeQuestionOffline extends ArrayAdapter<QuestionReponse> {
	private final Handler mHandler = new Handler();
	private Context appContext = null;
	private LayoutInflater layoutInflater;
	private ArrayList<QuestionReponse> objects = new ArrayList<QuestionReponse>();

	public AdapterListeQuestionOffline(Context context, int resource,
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
			convertView = layoutInflater.inflate(R.layout.colonne_quizz,
					parent, false);
			viewHolder = new ViewHolder();
			viewHolder.question = (TextView) convertView
					.findViewById(R.id.txtQuestion);
			viewHolder.btn1 = (Button) convertView.findViewById(R.id.btnOpt1);
			viewHolder.btn2 = (Button) convertView.findViewById(R.id.btnOpt2);
			viewHolder.btn3 = (Button) convertView.findViewById(R.id.btnOpt3);
			viewHolder.btn4 = (Button) convertView.findViewById(R.id.btnOpt4);
			convertView.setTag(viewHolder);
		} else {
			viewHolder = (ViewHolder) convertView.getTag();
		}
		
		String CorrectQ = tempItemList.getReponseCorrecte()
				.replace("\n", "").trim();
		
		viewHolder.btn1.setTag(tempItemList.getReponse1());
		//convertView.setId((int) tempItemList.getInt("id"));

		viewHolder.question.setText(tempItemList.getQuestion());

		viewHolder.btn1.setBackgroundResource(R.drawable.button_blue);
		viewHolder.btn2.setBackgroundResource(R.drawable.button_blue);
		viewHolder.btn3.setBackgroundResource(R.drawable.button_blue);
		viewHolder.btn4.setBackgroundResource(R.drawable.button_blue);
		
		Button CorrectBtn = null;
		if (IsCorrect(CorrectQ, tempItemList.getReponse1()))
				CorrectBtn = viewHolder.btn1;
		else if (IsCorrect(CorrectQ, tempItemList.getReponse2()))
				CorrectBtn = viewHolder.btn2;
		else if (IsCorrect(CorrectQ, tempItemList.getReponse3()))
				CorrectBtn = viewHolder.btn3;
		else if (IsCorrect(CorrectQ, tempItemList.getReponse4()))
			CorrectBtn = viewHolder.btn4;
		else CorrectBtn = null;
		
		viewHolder.btn1.setText(tempItemList.getReponse1());
		viewHolder.btn1.setOnClickListener(new PopupClickListener(tempItemList,
				tempItemList.getReponse1() , viewHolder.btn1, CorrectBtn));

		viewHolder.btn2.setText(tempItemList.getReponse2());
		viewHolder.btn2.setOnClickListener(new PopupClickListener(tempItemList,
				tempItemList.getReponse2(), viewHolder.btn2, CorrectBtn));

		viewHolder.btn3.setText(tempItemList.getReponse3());
		viewHolder.btn3.setOnClickListener(new PopupClickListener(tempItemList,
				tempItemList.getReponse3(), viewHolder.btn3, CorrectBtn));

		viewHolder.btn4.setText(tempItemList.getReponse4());
		viewHolder.btn4.setOnClickListener(new PopupClickListener(tempItemList,
				tempItemList.getReponse4(), viewHolder.btn4, CorrectBtn));
	
		return convertView;
	}
	
	public boolean IsCorrect(String st1, String st2)
	{
		if (st1.equalsIgnoreCase(st2.replace("\n", "").trim()))  
				return true; 
				else return false;
	}

	private class ViewHolder {
		Button btn1;
		Button btn2;
		Button btn3;
		Button btn4;
		TextView question;
	}

	public class MyRunnable implements Runnable {
		private QuestionReponse data;
		private Button btn;
		private Button qBtn;

		public MyRunnable(QuestionReponse _data, Button _btn, Button _qBtn) {
			this.data = _data;
			this.btn = _btn;
			this.qBtn = _qBtn;
		}

		public void run() {
			this.btn.setBackgroundResource(R.drawable.button_blue);
			this.qBtn.setBackgroundResource(R.drawable.button_blue);
			this.btn.clearAnimation();
			this.qBtn.clearAnimation();
			objects.remove(this.data);
			notifyDataSetChanged();
		}
	}

	private class PopupClickListener implements OnClickListener {
		String txt;
		Button btn;
		Button BtnCorrect;
		private QuestionReponse call;

		public PopupClickListener(QuestionReponse call, String txt, Button btn, Button BtnCorrect) {
			this.call = call;
			this.txt = txt;
			this.btn = btn;
			this.BtnCorrect = BtnCorrect;
		}

		@SuppressLint("ResourceAsColor")
		@Override
		public void onClick(View view) {
			String parseCorrect = this.call.getReponseCorrecte()
					.replace("\n", "").trim();
			String textCorrect = txt.replace("\n", "").trim();
			MyRunnable obj = new MyRunnable(this.call, btn, BtnCorrect);
			if (!parseCorrect.equalsIgnoreCase(textCorrect)) {
				((VsTimeQuranActivity) appContext).SetFalse();
				((VsTimeQuranActivity) appContext).playWrongSound();
				btn.setBackgroundResource(R.drawable.button_red);
				BtnCorrect.setBackgroundResource(R.drawable.button_green);

			} else {
				((VsTimeQuranActivity) appContext).SetCorrect();
				((VsTimeQuranActivity) appContext).rightSound();
				btn.setBackgroundResource(R.drawable.button_green);
			}
			mHandler.postDelayed(obj, 2 * 100);
		}
	}
}
