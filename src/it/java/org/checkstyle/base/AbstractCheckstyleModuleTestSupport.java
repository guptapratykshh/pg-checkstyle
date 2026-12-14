///////////////////////////////////////////////////////////////////////////////////////////////
// checkstyle: Checks Java source code and other text files for adherence to a set of rules.
// Copyright (C) 2001-2026 the original author or authors.
//
// This library is free software; you can redistribute it and/or
// modify it under the terms of the GNU Lesser General Public
// License as published by the Free Software Foundation; either
// version 2.1 of the License, or (at your option) any later version.
//
// This library is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
///////////////////////////////////////////////////////////////////////////////////////////////

package org.checkstyle.base;

import com.puppycrawl.tools.checkstyle.api.Configuration;
import com.puppycrawl.tools.checkstyle.utils.ModuleReflectionUtil;

public abstract class AbstractCheckstyleModuleTestSupport extends AbstractItModuleTestSupport {

    @Override
    protected boolean isTreeWalkerModule(Configuration moduleConfig) {
        boolean result = false;
        try {
            final Class<?> moduleClass = Class.forName(moduleConfig.getName());
            result = ModuleReflectionUtil.isCheckstyleTreeWalkerCheck(moduleClass)
                    || ModuleReflectionUtil.isTreeWalkerFilterModule(moduleClass);
        }
        catch (ClassNotFoundException ignored) {
            // Module configurations without a class name are treated as Checker children.
        }
        return result;
    }

}
