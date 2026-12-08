/*
 * Copyright 2002-2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.web.servlet.view.script;

import java.nio.file.Files;
import java.nio.file.Path;

import javax.script.Invocable;
import javax.script.ScriptEngine;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.springframework.web.context.support.StaticWebApplicationContext;
import org.springframework.web.testfixture.servlet.MockServletContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Resource resolution security tests for {@link ScriptTemplateView}.
 */
class ScriptTemplateViewResourceTests {

	@Test
	void getResourceRejectsPathTraversal(@TempDir Path tempDir) throws Exception {
		Path viewsDir = Files.createDirectories(tempDir.resolve("views"));
		Path validFile = Files.write(viewsDir.resolve("template.txt"), "ok".getBytes());
		Files.write(tempDir.resolve("secret.txt"), "secret".getBytes());

		ScriptTemplateConfigurer configurer = new ScriptTemplateConfigurer();
		configurer.setRenderFunction("render");
		StaticWebApplicationContext wac = new StaticWebApplicationContext();
		wac.setServletContext(new MockServletContext());
		wac.getBeanFactory().registerSingleton("scriptTemplateConfigurer", configurer);
		wac.refresh();

		ScriptTemplateView view = new ScriptTemplateView();
		view.setResourceLoaderPath(viewsDir.toUri().toString());
		view.setEngine(mock(InvocableScriptEngine.class));
		view.setApplicationContext(wac);

		assertThat(view.getResource("template.txt")).isNotNull();
		assertThat(view.getResource("template.txt").getFile().toPath()).isEqualTo(validFile);
		assertThat(view.getResource("../secret.txt")).isNull();
		assertThat(view.getResource("/../secret.txt")).isNull();
	}


	private interface InvocableScriptEngine extends ScriptEngine, Invocable {
	}

}
