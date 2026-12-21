package de.joerg_ruedenauer.dsa.reise.avespfade;

import com.fasterxml.jackson.core.JsonEncoding;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.deser.DeserializationProblemHandler;

import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.AbstractHttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.util.Assert;

import java.io.IOException;
import java.nio.charset.Charset;

/**
 * Created by Joerg on 01.05.2014.
 */
public class MappingTextHttpMessageConverter extends AbstractHttpMessageConverter<Object> {

        public static final Charset DEFAULT_CHARSET = Charset.forName("UTF-8");


        private ObjectMapper objectMapper = new ObjectMapper();

        private boolean prefixJson = false;


        /**
         * Construct a new {@code BindingJacksonHttpMessageConverter}.
         */
        public MappingTextHttpMessageConverter() {
            super(new MediaType("text", "html", DEFAULT_CHARSET));
        }

        /**
         * Return the underlying {@code ObjectMapper} for this view.
         */
        public ObjectMapper getObjectMapper() {
            return this.objectMapper;
        }

        public void setObjectMapper(ObjectMapper objectMapper) {
            Assert.notNull(objectMapper, "ObjectMapper must not be null");
            this.objectMapper = objectMapper;
        }

        /**
         * Indicate whether the JSON output by this view should be prefixed with "{} &&". Default is false.
         * <p>Prefixing the JSON string in this manner is used to help prevent JSON Hijacking.
         * The prefix renders the string syntactically invalid as a script so that it cannot be hijacked.
         * This prefix does not affect the evaluation of JSON, but if JSON validation is performed on the
         * string, the prefix would need to be ignored.
         */
        public void setPrefixJson(boolean prefixJson) {
            this.prefixJson = prefixJson;
        }


        @Override
        public boolean canRead(Class<?> clazz, MediaType mediaType) {
            JavaType javaType = getJavaType(clazz);
            return (this.objectMapper.canDeserialize(javaType) && canRead(mediaType));
        }

        @Override
        public boolean canWrite(Class<?> clazz, MediaType mediaType) {
            return (this.objectMapper.canSerialize(clazz) && canWrite(mediaType));
        }

        @Override
        protected boolean supports(Class<?> clazz) {
            // should not be called, since we override canRead/Write instead
            throw new UnsupportedOperationException();
        }

        @Override
        protected Object readInternal(Class<?> clazz, HttpInputMessage inputMessage)
                throws IOException, HttpMessageNotReadableException {

            JavaType javaType = getJavaType(clazz);
            try {
                objectMapper.enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY);
                return this.objectMapper.readValue(inputMessage.getBody(), javaType);
            }
            catch (IOException ex) {
                throw new HttpMessageNotReadableException("Could not read JSON: " + ex.getMessage(), ex);
            }
        }

        @Override
        protected void writeInternal(Object object, HttpOutputMessage outputMessage)
                throws IOException, HttpMessageNotWritableException {

            JsonEncoding encoding = getJsonEncoding(outputMessage.getHeaders().getContentType());
            JsonGenerator jsonGenerator =
                    this.objectMapper.getFactory().createJsonGenerator(outputMessage.getBody(), encoding);
            try {
                if (this.prefixJson) {
                    jsonGenerator.writeRaw("{} && ");
                }
                this.objectMapper.writeValue(jsonGenerator, object);
            }
            catch (IOException ex) {
                throw new HttpMessageNotWritableException("Could not write JSON: " + ex.getMessage(), ex);
            }
        }


        /**
         * Return the Jackson {@link JavaType} for the specified class.
         * <p>The default implementation returns {@link ObjectMapper#constructType(java.lang.reflect.Type)},
         * but this can be overridden in subclasses, to allow for custom generic collection handling.
         * For instance:
         * <pre class="code">
         * protected JavaType getJavaType(Class&lt;?&gt; clazz) {
         *   if (List.class.isAssignableFrom(clazz)) {
         *     return objectMapper.getTypeFactory().constructCollectionType(ArrayList.class, MyBean.class);
         *   } else {
         *     return super.getJavaType(clazz);
         *   }
         * }
         * </pre>
         * @param clazz the class to return the java type for
         * @return the java type
         */
        protected JavaType getJavaType(Class<?> clazz) {
            return objectMapper.constructType(clazz);
        }

        /**
         * Determine the JSON encoding to use for the given content type.
         * @param contentType the media type as requested by the caller
         * @return the JSON encoding to use (never <code>null</code>)
         */
        protected JsonEncoding getJsonEncoding(MediaType contentType) {
            if (contentType != null && contentType.getCharSet() != null) {
                Charset charset = contentType.getCharSet();
                for (JsonEncoding encoding : JsonEncoding.values()) {
                    if (charset.name().equals(encoding.getJavaName())) {
                        return encoding;
                    }
                }
            }
            return JsonEncoding.UTF8;
        }

    }
