package com.yolen.system.ops.service.impl;

import com.yolen.framework.exception.BusinessException;
import com.yolen.system.ops.service.IChangelogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

/**
 * @Author: YoLen
 * @Date: 2026/07/06 16:57
 * @Describe: 鏇存柊鏃ュ織鏈嶅姟瀹炵幇 鈥?璇诲彇 classpath 涓嬬殑 markdown 鏂囨。
 */
@Slf4j
@Service
public class ChangelogServiceImpl implements IChangelogService {

    @Override
    public String getChangelog() {
        try {
            ClassPathResource resource = new ClassPathResource("markdown/04-Changelog.md");
            return resource.getContentAsString(StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("璇诲彇鏇存柊鏃ュ織鏂囦欢澶辫触", e);
            throw new BusinessException("璇诲彇鏇存柊鏃ュ織澶辫触锛岃�绋嶅悗閲嶈瘯");
        }
    }

}
