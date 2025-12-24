package org.jeecg.tickets.utils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class LogUtil {
    private static final String LOG_PATH = "/data/server/log_/";
//    private static final String LOG_PATH = "D:\\A\\";
    static {
      try {
          File path = new File(LOG_PATH);
          if (!path.exists()) {
              path.mkdir();
          }
      }catch (Exception e){

      }
    }
    private static final ThreadPoolExecutor executor = new ThreadPoolExecutor(5, 5, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<Runnable>());
    public static void log(String str,Integer port){
        File logFile = new File(LOG_PATH+ LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))+"_"+port+".log");
        if (!logFile.exists()){
            try {
                logFile.createNewFile();

            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        }
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                try {
                    BufferedWriter bw = null;
                    bw = new BufferedWriter(new FileWriter(logFile, true));
                    bw.write(str);
                    bw.newLine();
                    bw.flush();
                    bw.close();
                }catch (Exception e){

                }
            }
        };
        executor.execute(runnable);

    }
}
