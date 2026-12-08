/*
 *  Copyright 2023 Red Hat
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package org.jboss.elemento.i18n.processor;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.Messager;
import javax.annotation.processing.RoundEnvironment;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.AnnotationValue;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.NestingKind;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.tools.Diagnostic.Kind;

import org.jboss.elemento.i18n.processor.MessageModel.ParamKind;
import org.jboss.elemento.i18n.processor.MessageModel.ParamModel;
import org.jboss.elemento.i18n.processor.common.Fragment;
import org.jboss.elemento.i18n.processor.common.MessageValidator;

import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.TypeName;

/**
 * Generates {@code <Bundle>Impl} and the fragment {@code META-INF/elemento-i18n/<namespace>.<Bundle>.json} for every
 * interface annotated with {@code @MessageBundle}.
 * <p>
 * Every rule is checked at build time and reported on the offending element. Nothing is generated for an invalid bundle.
 * <p>
 * The processor only writes files and never reads source files, so it also runs under Turbine (J2CL). It reads the
 * annotations by name and doesn't depend on {@code elemento-i18n} at runtime.
 */
public final class MessageBundleProcessor extends AbstractProcessor {

    static final String MESSAGE_BUNDLE = "org.jboss.elemento.i18n.MessageBundle";
    static final String MESSAGE = "org.jboss.elemento.i18n.Message";
    private static final String SAFE_HTML = "org.gwtproject.safehtml.shared.SafeHtml";
    private static final Set<String> NULLNESS_ANNOTATIONS = Set.of("Nullable", "NonNull");

    /** Bundles seen in this compilation (across rounds), {@code <namespace>.<Bundle>} → qualified name. */
    private final Map<String, String> bundles = new HashMap<>();

    @Override
    public Set<String> getSupportedAnnotationTypes() {
        return Set.of(MESSAGE_BUNDLE);
    }

    @Override
    public SourceVersion getSupportedSourceVersion() {
        return SourceVersion.latestSupported();
    }

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        TypeElement messageBundle = processingEnv.getElementUtils().getTypeElement(MESSAGE_BUNDLE);
        if (messageBundle != null) {
            for (Element element : roundEnv.getElementsAnnotatedWith(messageBundle)) {
                processBundle(element);
            }
        }
        return true;
    }

    // ------------------------------------------------------ bundle

    private void processBundle(Element element) {
        Messager messager = processingEnv.getMessager();
        if (element.getKind() != ElementKind.INTERFACE) {
            messager.printMessage(Kind.ERROR, "@MessageBundle can only be applied to interfaces", element);
            return;
        }
        TypeElement bundle = (TypeElement) element;
        if (bundle.getNestingKind() != NestingKind.TOP_LEVEL) {
            messager.printMessage(Kind.ERROR, "@MessageBundle can only be applied to top-level interfaces", bundle);
            return;
        }
        if (!bundle.getInterfaces().isEmpty()) {
            messager.printMessage(Kind.ERROR, "A @MessageBundle interface must not extend other interfaces", bundle);
            return;
        }
        String namespace = annotationValue(bundle, MESSAGE_BUNDLE, "namespace").orElse("");
        if (!MessageValidator.isValidNamespace(namespace)) {
            messager.printMessage(Kind.ERROR, "Invalid namespace '" + namespace + "': it must match [a-z][a-z0-9]*", bundle);
            return;
        }

        String simpleName = bundle.getSimpleName().toString();
        String bundleKey = namespace + "." + simpleName;
        String previous = bundles.putIfAbsent(bundleKey, bundle.getQualifiedName().toString());
        if (previous != null) {
            messager.printMessage(Kind.ERROR, "Duplicate message bundle " + bundleKey + ": already declared by "
                    + previous + ". Bundles with the same namespace and name share their message keys.", bundle);
            return;
        }
        List<ExecutableElement> methods = messageMethods(bundle);
        boolean valid = checkNonAbstractMethods(bundle) & checkOverloads(methods);
        List<MessageModel> messages = new ArrayList<>();
        for (ExecutableElement method : methods) {
            Optional<MessageModel> message = processMessage(method, Fragment.key(namespace, simpleName, ""));
            message.ifPresent(messages::add);
            valid &= message.isPresent();
        }
        if (!valid) {
            return;
        }

        String packageName = processingEnv.getElementUtils().getPackageOf(bundle).getQualifiedName().toString();
        BundleModel model = new BundleModel(packageName, simpleName, namespace, messages);
        try {
            new ImplWriter(processingEnv.getFiler()).write(model);
            new FragmentWriter(processingEnv.getFiler()).write(model);
        } catch (IOException e) {
            messager.printMessage(Kind.ERROR, "Unable to write the generated files of " + bundleKey + ": "
                    + e.getMessage(), bundle);
        }
    }

    private List<ExecutableElement> messageMethods(TypeElement bundle) {
        List<ExecutableElement> methods = new ArrayList<>();
        for (Element enclosed : bundle.getEnclosedElements()) {
            if (enclosed.getKind() == ElementKind.METHOD) {
                ExecutableElement method = (ExecutableElement) enclosed;
                if (!method.isDefault() && !method.getModifiers().contains(Modifier.STATIC)) {
                    methods.add(method);
                }
            }
        }
        return methods;
    }

    private boolean checkNonAbstractMethods(TypeElement bundle) {
        boolean valid = true;
        for (Element enclosed : bundle.getEnclosedElements()) {
            if (enclosed.getKind() == ElementKind.METHOD && annotationValue(enclosed, MESSAGE, "value").isPresent()) {
                ExecutableElement method = (ExecutableElement) enclosed;
                if (method.isDefault() || method.getModifiers().contains(Modifier.STATIC)) {
                    processingEnv.getMessager().printMessage(Kind.ERROR, "@Message is not allowed on default or static "
                            + "methods: only abstract methods are implemented", method);
                    valid = false;
                }
            }
        }
        return valid;
    }

    private boolean checkOverloads(List<ExecutableElement> methods) {
        Map<String, Integer> counts = new HashMap<>();
        methods.forEach(method -> counts.merge(method.getSimpleName().toString(), 1, Integer::sum));
        boolean valid = true;
        for (ExecutableElement method : methods) {
            if (counts.get(method.getSimpleName().toString()) > 1) {
                processingEnv.getMessager().printMessage(Kind.ERROR, "Message methods must not be overloaded: the method "
                        + "name is part of the message key", method);
                valid = false;
            }
        }
        return valid;
    }

    // ------------------------------------------------------ message

    private Optional<MessageModel> processMessage(ExecutableElement method, String keyPrefix) {
        Messager messager = processingEnv.getMessager();
        Optional<String> english = annotationValue(method, MESSAGE, "value");
        if (english.isEmpty()) {
            messager.printMessage(Kind.ERROR, "Abstract methods of a @MessageBundle must be annotated with @Message", method);
            return Optional.empty();
        }
        String javadoc = processingEnv.getElementUtils().getDocComment(method);
        if (javadoc == null || Descriptions.of(javadoc).isEmpty()) {
            messager.printMessage(Kind.ERROR, "Missing Javadoc: it is the description translators see", method);
            return Optional.empty();
        }
        if (!method.getTypeParameters().isEmpty()) {
            messager.printMessage(Kind.ERROR, "Message methods must not have type parameters", method);
            return Optional.empty();
        }
        Boolean richText = richText(method.getReturnType());
        if (richText == null) {
            messager.printMessage(Kind.ERROR, "Unsupported return type " + method.getReturnType()
                    + ": expected String or SafeHtml", method);
            return Optional.empty();
        }

        boolean valid = true;
        Map<String, ParamModel> parameters = new LinkedHashMap<>();
        for (VariableElement parameter : method.getParameters()) {
            ParamModel model = paramModel(parameter);
            if (ImplWriter.RESERVED_NAMES.contains(parameter.getSimpleName().toString())) {
                messager.printMessage(Kind.ERROR, "Parameter name '" + parameter.getSimpleName() + "' is reserved: it "
                        + "would hide a type used by the generated code. Reserved names: " + ImplWriter.RESERVED_NAMES,
                        parameter);
                valid = false;
            } else if (model == null) {
                messager.printMessage(Kind.ERROR, "Unsupported parameter type " + parameter.asType()
                        + ": expected int, long, double, String or an enum", parameter);
                valid = false;
            } else {
                parameters.put(model.name(), model);
            }
        }
        if (!valid) {
            return Optional.empty();
        }

        List<String> problems = new ArrayList<>(MessageValidator.validate(english.get(), parameters.keySet()));
        if (problems.isEmpty() && richText) {
            for (String select : MessageValidator.selectArguments(english.get())) {
                ParamModel parameter = parameters.get(select);
                if (parameter != null && parameter.kind() == ParamKind.STRING) {
                    problems.add("select on String parameter '" + select + "' is not allowed in a SafeHtml message: "
                            + "String arguments are HTML-escaped, so the selector may not match. Use an enum instead.");
                }
            }
        }
        if (!problems.isEmpty()) {
            problems.forEach(problem -> messager.printMessage(Kind.ERROR, keyPrefix + method.getSimpleName() + ": "
                    + problem, method));
            return Optional.empty();
        }
        MessageValidator.warnings(english.get()).forEach(warning -> messager.printMessage(Kind.WARNING,
                keyPrefix + method.getSimpleName() + ": " + warning, method));
        return Optional.of(new MessageModel(method.getSimpleName().toString(), english.get(), Descriptions.of(javadoc),
                List.copyOf(parameters.values()), richText));
    }

    private ParamModel paramModel(VariableElement parameter) {
        TypeMirror type = parameter.asType();
        String name = parameter.getSimpleName().toString();
        List<AnnotationSpec> annotations = nullnessAnnotations(parameter);
        boolean nullable = annotations.stream().anyMatch(a -> a.type().toString().endsWith(".Nullable"));
        ParamKind kind = switch (type.getKind()) {
            case INT -> ParamKind.INT;
            case LONG -> ParamKind.LONG;
            case DOUBLE -> ParamKind.DOUBLE;
            case DECLARED -> declaredKind(type);
            default -> null;
        };
        return kind == null ? null : new ParamModel(name, kind, TypeName.get(type).withoutAnnotations(), nullable,
                annotations);
    }

    private ParamKind declaredKind(TypeMirror type) {
        if (isType(type, String.class.getName())) {
            return ParamKind.STRING;
        }
        Element element = processingEnv.getTypeUtils().asElement(type);
        return element != null && element.getKind() == ElementKind.ENUM ? ParamKind.ENUM : null;
    }

    private List<AnnotationSpec> nullnessAnnotations(VariableElement parameter) {
        // declaration annotations live on the element, type-use annotations (e.g. JSpecify) on the type
        Map<String, AnnotationSpec> annotations = new LinkedHashMap<>();
        List<AnnotationMirror> mirrors = new ArrayList<>(parameter.getAnnotationMirrors());
        mirrors.addAll(parameter.asType().getAnnotationMirrors());
        for (AnnotationMirror mirror : mirrors) {
            String simpleName = mirror.getAnnotationType().asElement().getSimpleName().toString();
            if (NULLNESS_ANNOTATIONS.contains(simpleName)) {
                annotations.putIfAbsent(mirror.getAnnotationType().toString(), AnnotationSpec.get(mirror));
            }
        }
        return List.copyOf(annotations.values());
    }

    private Boolean richText(TypeMirror returnType) {
        if (isType(returnType, String.class.getName())) {
            return false;
        }
        return isType(returnType, SAFE_HTML) ? true : null;
    }

    private boolean isType(TypeMirror type, String qualifiedName) {
        if (type.getKind() != TypeKind.DECLARED) {
            return false;
        }
        TypeElement expected = processingEnv.getElementUtils().getTypeElement(qualifiedName);
        return expected != null && processingEnv.getTypeUtils().isSameType(
                processingEnv.getTypeUtils().erasure(type), processingEnv.getTypeUtils().erasure(expected.asType()));
    }

    private Optional<String> annotationValue(Element element, String annotation, String name) {
        for (AnnotationMirror mirror : element.getAnnotationMirrors()) {
            if (((TypeElement) mirror.getAnnotationType().asElement()).getQualifiedName().contentEquals(annotation)) {
                for (Map.Entry<? extends ExecutableElement, ? extends AnnotationValue> entry
                        : processingEnv.getElementUtils().getElementValuesWithDefaults(mirror).entrySet()) {
                    if (entry.getKey().getSimpleName().contentEquals(name)) {
                        return Optional.of(String.valueOf(entry.getValue().getValue()));
                    }
                }
            }
        }
        return Optional.empty();
    }
}
