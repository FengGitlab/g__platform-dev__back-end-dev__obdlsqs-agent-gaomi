package lab.s2jh.core.util;

import lab.s2jh.core.context.SpringContextHolder;
import lab.s2jh.core.exception.ServiceException;
import lab.s2jh.support.service.DynamicConfigService;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.ConnectException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class TleUtils {
    public static final String TLE_URL_PREFIX = "http://www.celestrak.com/cgi-bin/TLE.pl?CATNR=";
    public static final String KEY_TLE_FILE_ROOT = "tle_file_root";

    public static List<String> getTleByCode(String code) throws ConnectException, ServiceException {
        String url = TLE_URL_PREFIX + code;

        String requestResult = null;
        requestResult = HttpClientUtils.doGet(url).toUpperCase();

        if (EmptyUtil.isEmpty(requestResult)) {
            throw new ConnectException("can not connect to www.celestrak.com");
        }

//		int begin = requestResult.indexOf("<PRE>") + 5;
//		int end = requestResult.indexOf("</PRE>");
//		String threeLineStr = requestResult.substring(begin, end).trim();
        String threeLineStr = requestResult.trim();

        List<String> lines = Arrays.stream(threeLineStr.split("\n")).map(String::trim).collect(Collectors.toList());

        if (EmptyUtil.isEmpty(lines) || lines.size() != 3) {
            throw new ConnectException("the result is not supported: " + requestResult);
        }

        return lines;
    }

    public static void saveTleToFile(String tle) throws IOException {
        if (EmptyUtil.isEmpty(tle)) {
            return;
        }

        DynamicConfigService configService = SpringContextHolder.getBean(DynamicConfigService.class);
        String tle_file_root = configService.getString(KEY_TLE_FILE_ROOT);

        if (EmptyUtil.isEmpty(tle_file_root)) {
            return;
        }

        File root = new File(tle_file_root);
        if (!root.exists() || !root.isDirectory()) {
            throw new FileNotFoundException("tle file root does not exist");
        }

        String time = DateUtils.formatDate(new Date(), "yyyyMMddHHmmss");
        String tlePath = root + "\\TLEDATA_" + time + ".txt";
        FileUtils.writeStringToFile(new File(tlePath), tle);
    }
}
