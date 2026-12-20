package framework.core.annotation.compose;

import framework.core.annotation.meta.Controller;
import framework.core.annotation.meta.ResponseBody;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Controller
@ResponseBody
public @interface RestController {
}
