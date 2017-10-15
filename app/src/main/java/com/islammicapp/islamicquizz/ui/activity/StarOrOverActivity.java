package com.islammicapp.islamicquizz.ui.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.islammicapp.islamicquizz.R;
import com.islammicapp.islamicquizz.base.SimpleActivity;
import com.islammicapp.islamicquizz.utils.Constants;

import de.keyboardsurfer.android.widget.crouton.Crouton;

public class StarOrOverActivity extends SimpleActivity {
    private String isOver = "";
	private String isFrom = "";
	private TextView textViewFalseQ, textViewCorrectQ, textViewLevel;
	private SharedPreferences settings;
	private LinearLayout layoutInfoGame, levelimageview, levelVsTimeImageview;
	private ImageView ImageViewLevel1, ImageViewLevel2, ImageViewLevel3,
	ImageViewLevel4, ImageViewLevel5, ImageViewLevel6, ImageViewLevel7, ImageViewLevelWin, imagephone;
	private ImageView ImageViewVsTimeLevel1, ImageViewVsTimeLevel2, ImageViewVsTimeLevel3, ImageViewVsTimeLevel4, ImageViewVsTimeLevel5, ImageViewVsTimeLevel6;
	private int Level;
	private int levelToOpen = 0;
	private Button btn;

	@Override
    protected int getLayout() {
        return R.layout.activity_star_or_over;
    }

    @Override
    protected void initEventAndData() {
        btn = (Button) findViewById(R.id.ButtonStarNewGame);
		TextView oerOrWin = (TextView) findViewById(R.id.textViewOverOrWIn);
		textViewFalseQ = (TextView) findViewById(R.id.textViewFalseQ);
		textViewCorrectQ = (TextView) findViewById(R.id.textViewCorrectQ);
		textViewLevel = (TextView) findViewById(R.id.textViewRestQ);
		layoutInfoGame = (LinearLayout) findViewById(R.id.layoutInfoGame);
		levelimageview  = (LinearLayout) findViewById(R.id.levelimageview);
		levelVsTimeImageview = (LinearLayout) findViewById(R.id.levelVsTimeImageview);
		imagephone = (ImageView) findViewById(R.id.imageView1);
		ImageViewLevel1 = (ImageView) findViewById(R.id.ImageViewLevel1);
		ImageViewLevel2 = (ImageView) findViewById(R.id.ImageViewLevel2);
		ImageViewLevel3 = (ImageView) findViewById(R.id.ImageViewLevel3);
		ImageViewLevel4 = (ImageView) findViewById(R.id.imageViewLevel4);
		ImageViewLevel5 = (ImageView) findViewById(R.id.ImageViewlevel5);
		ImageViewLevel6 = (ImageView) findViewById(R.id.ImageViewlevel6);
		ImageViewLevel7 = (ImageView) findViewById(R.id.ImageViewlevel7);
		ImageViewLevelWin = (ImageView) findViewById(R.id.ImageViewlevelwin);

		ImageViewVsTimeLevel1 = (ImageView) findViewById(R.id.ImageVsTimeViewLevel1);
		ImageViewVsTimeLevel2 = (ImageView) findViewById(R.id.ImageVsTimeViewLevel2);
		ImageViewVsTimeLevel3 = (ImageView) findViewById(R.id.ImageVsTimeViewLevel3);
		ImageViewVsTimeLevel4 = (ImageView) findViewById(R.id.ImageVsTimeViewLevel4);
		ImageViewVsTimeLevel5 = (ImageView) findViewById(R.id.ImageVsTimeViewlevel5);
		ImageViewVsTimeLevel6 = (ImageView) findViewById(R.id.ImageVsTimeViewlevel6);

        ImageViewLevelClickListener();
        settings = getSharedPreferences("preferences", 0);
		isFrom = "quran";
		btn.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
                beginPlayingGame();
            }
		});
		Intent intent = getIntent();
		Bundle bundle = intent.getExtras();
		if (bundle != null) {
			isOver = bundle.getString("isOver");
			isFrom = bundle.getString("isFrom");
		}

		if (isFrom.equalsIgnoreCase("quran") && !isFrom.isEmpty())
		{
			levelVsTimeImageview.setVisibility(View.GONE);
			levelimageview.setVisibility(View.VISIBLE);
			RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
			params.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
            params.addRule(RelativeLayout.CENTER_HORIZONTAL, RelativeLayout.TRUE);
            params.setMargins(0, 0, 0, 5);
            levelimageview.setLayoutParams(params);
			btn.setVisibility(View.GONE);
		} else if (isFrom.equalsIgnoreCase("time") && !isFrom.isEmpty()) {
            levelimageview.setVisibility(View.GONE);
			levelVsTimeImageview.setVisibility(View.VISIBLE);

			RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
			params.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
			params.addRule(RelativeLayout.CENTER_HORIZONTAL, RelativeLayout.TRUE);
			params.setMargins(0, 0, 0, 5);
			levelVsTimeImageview.setLayoutParams(params);
			btn.setVisibility(View.GONE);
		}
		if (isOver.equalsIgnoreCase("new") && !isOver.isEmpty()) {
			layoutInfoGame.setVisibility(View.GONE);
			if (isFrom.equalsIgnoreCase("quran") && !isFrom.isEmpty()) {
				oerOrWin.setText(getString(R.string.StarOverQurantQuizz));
				imagephone.setImageResource(R.drawable.quranquizz);
				Level = settings.getInt("NiveauQuizzQuaran", 1);
				InitLevelBackground(Level, "quran");
			} else if (isFrom.equalsIgnoreCase("time") && !isFrom.isEmpty()) {
				oerOrWin.setText(getString(R.string.StarOverTimeQuizz));
				imagephone.setImageResource(R.drawable.vstime);
				Level = settings.getInt("NiveauVsTime", 1);
				InitLevelBackground(Level, "quran");
			}
		} else {
			int nbCorrect;
			int nbFalse;

            if (isFrom.equalsIgnoreCase("quran") && !isFrom.isEmpty()) {
				layoutInfoGame.setVisibility(View.VISIBLE);
				nbCorrect = settings.getInt("CorrectQQuarant", 0);
				nbFalse = settings.getInt("FalseQQuran", 0);
				Level = settings.getInt("NiveauQuizzQuaran", 1);
				textViewFalseQ.setText(nbFalse + "");
				textViewCorrectQ.setText(nbCorrect + "");
				textViewLevel.setText(Level + "");
				InitLevelBackground(Level, "quran");
				imagephone.setImageResource(R.drawable.quranquizz);
				PlayAds();
			}
			if (isFrom.equalsIgnoreCase("time") && !isFrom.isEmpty()) {
				nbCorrect = settings.getInt("NBcorrectQ", 0);
				nbFalse = settings.getInt("NBFalseQ", 0);
				Level = settings.getInt("NiveauVsTime", 1);
				textViewFalseQ.setText(nbFalse + "");
				textViewCorrectQ.setText(nbCorrect + "");
				textViewLevel.setText(Level + "");
				InitLevelBackground(Level, "time");
				imagephone.setImageResource(R.drawable.vstime);
				PlayAds();
			}
		}
		if (isOver.equalsIgnoreCase("over") && !isOver.isEmpty()) {
			oerOrWin.setText(getString(R.string.youOver));
			btn.setText(getString(R.string.replay));
			imagephone.setImageResource(R.drawable.gameover);
		} else if (isOver.equalsIgnoreCase("win") && !isOver.isEmpty()) {
			oerOrWin.setText(getString(R.string.youWin));
			btn.setText(getString(R.string.replay));
		} else if (isOver.equalsIgnoreCase("quit") && !isOver.isEmpty()) {
			oerOrWin.setText(getString(R.string.youExit));
			btn.setText(getString(R.string.replay));
		}
	}

	public void PlayAds()
	{
	}

    public void InitLevelBackground(int pos, String from) {
		if (Level > 0) {
            ImageViewLevel1.setImageResource(R.drawable.level);
            ImageViewVsTimeLevel1.setImageResource(R.drawable.level);
        }
		if (Level > 1) {
            ImageViewLevel2.setImageResource(R.drawable.level2);
            ImageViewVsTimeLevel2.setImageResource(R.drawable.level2);
        }
		if (Level > 2) {
			ImageViewLevel3.setImageResource(R.drawable.level3);
            ImageViewVsTimeLevel3.setImageResource(R.drawable.level3);
        }
		if (Level > 3) {
            ImageViewLevel4.setImageResource(R.drawable.level4);
            ImageViewVsTimeLevel4.setImageResource(R.drawable.level4);
        }
		if (Level > 4) {
            ImageViewLevel5.setImageResource(R.drawable.level5);
            ImageViewVsTimeLevel5.setImageResource(R.drawable.level5);
        }
		if (Level > 5) {
            ImageViewLevel6.setImageResource(R.drawable.level6);
            ImageViewVsTimeLevel6.setImageResource(R.drawable.level6);
        }
		if (Level > 6) {
            ImageViewLevel7.setImageResource(R.drawable.level7);
        }

		int IsWinAllGame = settings.getInt("IsWinQuran", 0);
		if (IsWinAllGame == 1)
			ImageViewLevelWin.setImageResource(R.drawable.winlevel);
	}

	private void beginPlayingGame() {
		OpenActivityToPlay();
	}

	public void OpenActivityToPlay() {
		if (isFrom.equalsIgnoreCase("quran") && !isFrom.isEmpty()) {
			startActivity(new Intent(getApplicationContext(),
                    VsTimeQuranActivity.class));
			finish();

		} else if (isFrom.equalsIgnoreCase("time") && !isFrom.isEmpty()) {
			startActivity(new Intent(getApplicationContext(),
                    VsTimeQuizActivity.class));
			finish();
		}
	}
	
	public void OpenActivityToPlayWithLevel() {
		RemoveToast();
		if (isFrom.equalsIgnoreCase("quran") && !isFrom.isEmpty()) {
			Intent quranintent = new Intent(getApplicationContext(),
					VsTimeQuranActivity.class);
			quranintent.putExtra("PlayWithLevel", levelToOpen);
			startActivity(quranintent);
			finish();

		} else if (isFrom.equalsIgnoreCase("time") && !isFrom.isEmpty()) {
			Intent quranintent = new Intent(getApplicationContext(),
					VsTimeQuizActivity.class);
			quranintent.putExtra("PlayWithLevel", levelToOpen);
			startActivity(quranintent);
			finish();
		}
	}

	@Override
	public void onBackPressed() {
		super.onBackPressed();
		RemoveToast();
		if (isFrom.equalsIgnoreCase("quran") && !isFrom.isEmpty()) {
			Constants.isFromActivity = "quran";
		} else if (isFrom.equalsIgnoreCase("time") && !isFrom.isEmpty()) {
			Constants.isFromActivity = "time";
		}
        this.finish();
	}
	
	public void ImageViewLevelClickListener() {
		ImageViewLevel1.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				levelToOpen = 1;
				OpenActivityToPlayWithLevel();
			}
		});

		ImageViewLevel2.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				if (Level > 1) {
					levelToOpen = 2;
				OpenActivityToPlayWithLevel();
		           
				} else
				{
					RemoveToast();
					ShowInfoToast(getString(R.string.levelclosed));
				}
			}
		});
		ImageViewLevel3.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				if (Level > 2) {
					levelToOpen = 3;
					
							OpenActivityToPlayWithLevel();
						
				} else
				{
					RemoveToast();
					ShowInfoToast(getString(R.string.levelclosed));
				}
			}
		});

		ImageViewLevel4.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				if (Level > 3) {
					levelToOpen = 4;
				
							OpenActivityToPlayWithLevel();
							
				} else
				{
					RemoveToast();
					ShowInfoToast(getString(R.string.levelclosed));
				}
			}
		});
		ImageViewLevel5.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				if (Level > 4) {
					levelToOpen = 5;
					 
							OpenActivityToPlayWithLevel();
						  
				} else
				{
					RemoveToast();
					ShowInfoToast(getString(R.string.levelclosed));
				}
			}
		});
		ImageViewLevel6.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				if (Level > 5) {
					levelToOpen = 6;
				
							OpenActivityToPlayWithLevel();
							
				} else
				{
					RemoveToast();
					ShowInfoToast(getString(R.string.levelclosed));
				}
			}
		});
		ImageViewLevel7.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				if (Level > 6) {
					levelToOpen = 7;
				
							OpenActivityToPlayWithLevel();
							
				} else
				{
					RemoveToast();
					ShowInfoToast(getString(R.string.levelclosed));
				}
			}
		});

		ImageViewLevel7.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				if (Level > 6) {
					levelToOpen = 7;

					OpenActivityToPlayWithLevel();

				} else {
					RemoveToast();
					ShowInfoToast(getString(R.string.levelclosed));
				}
			}
		});


		ImageViewLevelWin.setOnClickListener(new OnClickListener() {
			@Override
            public void onClick(View v) {
				if (Level > 7) {
					levelToOpen = 8;

					OpenActivityToPlayWithLevel();

				} else {
					RemoveToast();
					ShowInfoToast(getString(R.string.levelclosed));
				}
			}
        });

		ImageViewVsTimeLevel1.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				levelToOpen = 1;
				OpenActivityToPlayWithLevel();
			}
		});

        ImageViewVsTimeLevel2.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Level > 1) {
                    levelToOpen = 2;
                    OpenActivityToPlayWithLevel();
                } else
                {
					RemoveToast();
                    ShowInfoToast(getString(R.string.levelclosed));
                }
            }
        });

        ImageViewVsTimeLevel3.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Level > 2) {
                    levelToOpen = 3;
                    OpenActivityToPlayWithLevel();
                } else
                {
					RemoveToast();
                    ShowInfoToast(getString(R.string.levelclosed));
                }
            }
        });

        ImageViewVsTimeLevel4.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Level > 3) {
                    levelToOpen = 4;
                    OpenActivityToPlayWithLevel();
                } else
                {
                    ShowInfoToast(getString(R.string.levelclosed));
                }
            }
        });

        ImageViewVsTimeLevel5.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Level > 4) {
                    levelToOpen = 5;
                    OpenActivityToPlayWithLevel();
                } else
                {
					RemoveToast();
                    ShowInfoToast(getString(R.string.levelclosed));
                }
            }
        });

        ImageViewVsTimeLevel6.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Level > 5) {
                    levelToOpen = 6;
                    OpenActivityToPlayWithLevel();
                } else
                {
					RemoveToast();
                    ShowInfoToast(getString(R.string.levelclosed));
                }
            }
        });
	}
	
	public void ShowInfoToast(String txt) {
		LayoutInflater inflater = getLayoutInflater();
		View layout = inflater.inflate(R.layout.toast_info,
				(ViewGroup) findViewById(R.id.rootLayout));
		TextView text = (TextView) layout.findViewById(R.id.message);
		text.setText(txt);
		Crouton.show(this, layout);
	}

	public void RemoveToast()
	{
		Crouton.cancelAllCroutons();
	}
}
