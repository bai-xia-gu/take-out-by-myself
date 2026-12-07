package com.baixiagu.takeout.review.ai;

import com.baixiagu.takeout.review.entity.Review;
import org.springframework.stereotype.Component;

@Component
public class TemplateAiDraftProvider implements AiDraftProvider {

    @Override
    public String draft(Review review) {
        int rating = review.getRating() == null ? 5 : review.getRating();
        if (rating <= 2) {
            return "非常抱歉这次让您失望了，我们已经复盘了出餐和打包环节，"
                    + "下次会重点检查，也让店长跟进您的这一单。";
        }
        if (rating == 3) {
            return "感谢您的反馈，口味和配送时效我们还在优化，"
                    + "欢迎您下次再试试，有任何问题随时告诉我们。";
        }
        return "感谢您的认可，很高兴您喜欢，我们会继续保持出餐速度和口味，"
                + "期待您下次光临。";
    }

}
