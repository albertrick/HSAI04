package com.example.hsai04;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.method.ScrollingMovementMethod;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private final String TAG = "MainActivity";
    private TextView tVGameArea;
    private EditText eTUserInput;
    private LoadingDialog loadingDialog;

    private GeminiChatManager chatManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();

        chatManager = GeminiChatManager.getInstance(this, getString(R.string.SYSTEM_PROMPT));

        getFirstQuestion();

    }

    private void initViews() {
        eTUserInput = findViewById(R.id.eTUserInput);
        tVGameArea = findViewById(R.id.tVGameArea);
        tVGameArea.setMovementMethod(new ScrollingMovementMethod());
        loadingDialog = new LoadingDialog(this);
    }

/**
 * This method retrieves the first question from the chat manager and displays it in the TextView.
 */
    private void getFirstQuestion() {
        String prompt = getString(R.string.CHAT_FIRST_PROMPT);
        loadingDialog.show("Sent Prompt", "Waiting for response...");
        chatManager.sendChatMessage(prompt,
                new GeminiCallback() {
                    @Override
                    public void onSuccess(String result) {
                        loadingDialog.dismiss();
                        Log.i(TAG, "getFirstQuestion/ Response Arrived OK");
                        tVGameArea.append(result + "\n");
                    }

                    @Override
                    public void onFailure(Throwable error) {
                        loadingDialog.dismiss();
                        String strDisplay = "Error: " + error.getMessage();
                        Log.e(TAG, "getFirstQuestion/ " + strDisplay);
                        tVGameArea.append("\n" + strDisplay + "\n");
                    }
                });
    }

    /**
     * This method is called when the user clicks the "Send" button.
     * It retrieves the user input, hides the keyboard, and processes the input.
     *
     * @param view The view that was clicked.
     */
    public void sendUserInput(View view) {
        InputMethodManager imm = (InputMethodManager) this.getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        String userInput = eTUserInput.getText().toString();
        if (userInput.isEmpty()) {
            Toast.makeText(this, "Please enter your answer", Toast.LENGTH_LONG).show();
        } else {
            SpannableString spanString = new SpannableString("\n" + "תשובתך:" + "\n" + userInput + "\n");
            spanString.setSpan(new StyleSpan(Typeface.BOLD), 0, spanString.length(), 0);
            spanString.setSpan(new StyleSpan(Typeface.ITALIC), 0, spanString.length(), 0);
            tVGameArea.append(spanString);
            eTUserInput.setText("");
            processUserInput(userInput);
        }
    }

    /**
     * This method processes the user input by sending it to the chat manager and displaying the response.
     *
     * @param userInput The user input to be processed.
     */
    private void processUserInput(String userInput) {
        loadingDialog.show("Sent Prompt", "Waiting for response...");
        chatManager.sendChatMessage(userInput,
                new GeminiCallback() {
                    @Override
                    public void onSuccess(String result) {
                        loadingDialog.dismiss();
                        Log.i(TAG, "processUserInput/ Response Arrived OK");
                        tVGameArea.append("\n" + result + "\n");
                    }

                    @Override
                    public void onFailure(Throwable error) {
                        loadingDialog.dismiss();
                        String strDisplay = "Error: " + error.getMessage();
                        Log.e(TAG, "processUserInput/ " + strDisplay);
                        tVGameArea.append("\n" + strDisplay + "\n");
                    }
                });
    }
 }
