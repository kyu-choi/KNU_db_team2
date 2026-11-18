package Team2.Global;

import java.io.File;
import java.util.UUID;

public class FileTools {

	static final String loc="temp/"; //TEMP 공간은 www-data 또는 다른 사용자의 실행 쓰기 권한 방지 (777 절대금지)
	
	public static void checkDirectory(String root) {
		File file =new File(root + "/" + loc);
		if(file.exists()==false)
			file.mkdirs();
	}
	public static String getFilePath(String root) {
		return root + "/" + loc;
	}
	public static String getRandomFileName(String fileExtension) {
		return UUID.randomUUID() + "." + fileExtension;
	}
}
