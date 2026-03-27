package liexiot.web.ide.debug.plugins.jsr223;

import liexiot.web.ide.debug.plugins.core.exception.MagicAPIException;
import java.util.Map;
import javax.script.Compilable;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.SimpleBindings;

/**
 * JSR223瑙勮寖鏀寔
 *
 * @author mxd
 */
public class JSR223LanguageProvider implements LanguageProvider {

  ScriptEngineManager scriptEngineManager = new ScriptEngineManager();

  @Override
  public boolean support(String languageName) {
    return scriptEngineManager.getEngineByName(languageName) != null;
  }

  @Override
  public Object execute(String languageName, String script, Map<String, Object> context)
      throws Exception {
    ScriptEngine scriptEngine = scriptEngineManager.getEngineByName(languageName);
    if (scriptEngine instanceof Compilable) {
      Compilable compilable = (Compilable) scriptEngine;
      try {
        return compilable.compile(script).eval(new SimpleBindings(context));
      } catch (Exception e) {
        throw new MagicAPIException(String.format("缂栬瘧%s鍑洪敊", languageName), e);
      }
    } else {
      return scriptEngine.eval(script, new SimpleBindings(context));
    }
  }
}

