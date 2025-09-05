package org.jeecg.common.util;


import com.huaban.analysis.jieba.JiebaSegmenter;

import java.util.List;

/**
 * jieba分词
 *
 */

public class JieBaUtil {

    // 日志打印
    // private static final Logger LOGGER = LoggerFactory.getLogger(JieBaUtil.class);

    // 初始化操作
    private static JiebaSegmenter segmenter = new JiebaSegmenter();

    /**
     * 获取分词内容
     */
    public static List<String> getSignaleWord(String words) {

        // 精确模式
        return segmenter.sentenceProcess(words);

        // String content = "每日1次，每次1支。";
        // JiebaSegmenter segmenter = new JiebaSegmenter();
        // List<String> result = segmenter.sentenceProcess(content);
        // System.out.println("分词：" + result);
        // //↓↓↓↓自定义分词器↓↓↓↓↓
        // Path path = Paths.get("D:\\资料\\fkck.txt");
        // WordDictionary.getInstance().loadUserDict(path);
        // List<String> result2 = segmenter.sentenceProcess(content);
        // System.out.println("自定义分词：" + result2);

    }

}
