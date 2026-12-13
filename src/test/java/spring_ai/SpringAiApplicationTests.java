package spring_ai;

import lombok.experimental.Helper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import spring_ai.helper.helper;
import spring_ai.services.ChatServices;

@SpringBootTest
class SpringAiApplicationTests {

	@Test
	void contextLoads() {
	}

	@Autowired
	private ChatServices chatServices;

	@Test
	void saveDataVectororDatabase(){
		System.out.println("Saving data to database");
		this.chatServices.saveData(helper.getData());

		System.out.println("Data save successpully");
	}

}
