package ar.uba.fi.tesis.lib.utils;

import java.net.URI;
import java.net.URL;

public class ResourceLoader {

	public static String getPath(String path) {
		String fullPath = path;
		URL url = ResourceLoader.class.getResource(path);
		try {
			URI uri = new URI(url.toString());
			fullPath = uri.getPath().replace("/D:/", "D:/");
		} catch (Exception e) {
		}
		return fullPath;
	}

}
