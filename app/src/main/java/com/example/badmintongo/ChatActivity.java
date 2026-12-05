package com.example.badmintongo;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.badmintongo.databinding.ActivityChatBinding;
import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity {
    private ActivityChatBinding binding;
    private ChatAdapter chatAdapter;
    private final List<ChatMessage> aiMessages = new ArrayList<>();
    private final List<ChatMessage> ownerMessages = new ArrayList<>();
    private boolean isAiTab = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SystemBarHelper.setupEdgeToEdgeWithBottomBar(
                this,
                binding.getRoot().getChildAt(0),
                binding.getRoot().getChildAt(binding.getRoot().getChildCount() - 1)
        );
        AnimationHelper.applyPressEffect(binding.btnBack, binding.btnSend, binding.btnTabAi, binding.btnTabOwner);

        binding.btnBack.setOnClickListener(v -> finish());

        chatAdapter = new ChatAdapter(aiMessages);
        binding.rvMessages.setLayoutManager(new LinearLayoutManager(this));
        binding.rvMessages.setAdapter(chatAdapter);

        aiMessages.add(new ChatMessage("Xin chào! Tôi có thể giúp gì cho buổi tập cầu hôm nay?", false, "Vừa xong"));
        ownerMessages.add(new ChatMessage("Chào bạn, bạn cần hỗ trợ đặt sân hay dịch vụ gì ạ?", false, "Vừa xong"));
        chatAdapter.notifyDataSetChanged();

        binding.btnTabAi.setOnClickListener(v -> {
            isAiTab = true;
            binding.btnTabAi.setBackgroundResource(R.drawable.bg_button_neon);
            binding.btnTabAi.setTextColor(0xFF0B0E09);
            binding.btnTabOwner.setBackgroundResource(android.R.color.transparent);
            binding.btnTabOwner.setTextColor(0xFFFFFFFF);
            chatAdapter.setMessages(aiMessages);
        });

        binding.btnTabOwner.setOnClickListener(v -> {
            isAiTab = false;
            binding.btnTabOwner.setBackgroundResource(R.drawable.bg_button_neon);
            binding.btnTabOwner.setTextColor(0xFF0B0E09);
            binding.btnTabAi.setBackgroundResource(android.R.color.transparent);
            binding.btnTabAi.setTextColor(0xFFFFFFFF);
            chatAdapter.setMessages(ownerMessages);
        });

        binding.btnSend.setOnClickListener(v -> {
            String content = binding.edtMessage.getText().toString().trim();
            if (!content.isEmpty()) {
                AnimationHelper.vibrateLight(binding.btnSend);
                ChatMessage newMsg = new ChatMessage(content, true, "Vừa xong");
                if (isAiTab) {
                    aiMessages.add(newMsg);
                } else {
                    ownerMessages.add(newMsg);
                }
                chatAdapter.notifyItemInserted((isAiTab ? aiMessages : ownerMessages).size() - 1);
                binding.rvMessages.scrollToPosition((isAiTab ? aiMessages : ownerMessages).size() - 1);
                binding.edtMessage.setText("");
            }
        });
    }
}
