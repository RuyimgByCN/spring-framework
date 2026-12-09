/*
 * Copyright 2002-2019 the original author or authors.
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

package org.springframework.core.type.classreading;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

import org.junit.jupiter.api.Test;

import org.springframework.asm.AnnotationVisitor;
import org.springframework.asm.ClassWriter;
import org.springframework.asm.Opcodes;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.type.AbstractAnnotationMetadataTests;
import org.springframework.core.type.AnnotationMetadata;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link SimpleAnnotationMetadata} and
 * {@link SimpleAnnotationMetadataReadingVisitor}.
 *
 * @author Phillip Webb
 */
class SimpleAnnotationMetadataTests extends AbstractAnnotationMetadataTests {

	@Override
	protected AnnotationMetadata get(Class<?> source) {
		try {
			return new SimpleMetadataReaderFactory(
					source.getClassLoader()).getMetadataReader(
							source.getName()).getAnnotationMetadata();
		}
		catch (Exception ex) {
			throw new IllegalStateException(ex);
		}
	}

	@Test
	void readJava25ClassFile() throws Exception {
		assertThat(Opcodes.V25).isEqualTo(69);

		ClassWriter cw = new ClassWriter(0);
		cw.visit(Opcodes.V25, Opcodes.ACC_PUBLIC, "com/example/Java25Sample", null, "java/lang/Object", null);
		AnnotationVisitor av = cw.visitAnnotation(
				"L" + Java25Marker.class.getName().replace('.', '/') + ";", true);
		av.visitEnd();
		cw.visitEnd();

		byte[] bytes = cw.toByteArray();
		assertThat(((bytes[6] & 0xFF) << 8) | (bytes[7] & 0xFF)).isEqualTo(69);

		MetadataReader reader = new SimpleMetadataReaderFactory(getClass().getClassLoader())
				.getMetadataReader(new ByteArrayResource(bytes));
		AnnotationMetadata metadata = reader.getAnnotationMetadata();
		assertThat(metadata.getClassName()).isEqualTo("com.example.Java25Sample");
		assertThat(metadata.isAnnotated(Java25Marker.class.getName())).isTrue();
	}

	@Retention(RetentionPolicy.RUNTIME)
	@interface Java25Marker {
	}

}
