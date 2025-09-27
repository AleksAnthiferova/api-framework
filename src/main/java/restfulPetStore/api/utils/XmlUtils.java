package restfulPetStore.api.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;

public class XmlUtils {
	private static final XmlMapper xmlMapper = new XmlMapper();

	public static String toXml(Object obj) {
		try {
			return xmlMapper.writeValueAsString(obj);
		} catch (JsonProcessingException e) {
			throw new RuntimeException("Failed to serialize object to XML", e);
		}
	}
}