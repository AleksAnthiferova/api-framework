package restfulPetStore.api.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JacksonXmlRootElement(localName = "Pet")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Pet {

	@JacksonXmlProperty(localName = "id")
	private Long id;
	@JacksonXmlProperty(localName = "name")
	private String name;
	@JacksonXmlProperty(localName = "status")
	private String status;
	@JacksonXmlProperty(localName = "category")
	private Category category;
	@JacksonXmlElementWrapper(localName = "photoUrls")
	@JacksonXmlProperty(localName = "photoUrl")
	private List<String> photoUrls;
	@JacksonXmlElementWrapper(localName = "tags")
	@JacksonXmlProperty(localName = "tag")
	private List<Tag> tags;

	public Pet(long id, String name, String status) {
		this.id = id;
		this.name = name;
		this.status = status;
	}
}
