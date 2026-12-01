#!/usr/bin/env ruby
# frozen_string_literal: true

require 'json'
require 'pathname'

class AocIntegrity
  ROOT = Pathname.new(__dir__).join('../..').realpath
  DAY_FOLDER = /\Aday\d+\z/
  DAY_REFERENCE = /\bday(\d|\*|\?|\[)/
  PATH_KEYS = %w[file_path notebook_path path directory target_file].freeze
  BLOCKED_EXIT_CODE = 2

  def self.run(raw_payload)
    new(JSON.parse(raw_payload)).run
  end

  def initialize(payload)
    @tool_input = payload['tool_input'] || {}
    @tool_info = payload['tool_info'] || {}
  end

  def run
    reason = reason_to_block
    return unless reason

    warn blocked_message(reason)
    exit BLOCKED_EXIT_CODE
  end

  private

  attr_reader :tool_input, :tool_info

  def reason_to_block
    path = paths.find { |candidate| day_folder?(candidate) }

    if path
      "this action would access #{path}."
    elsif day_reference?(tool_input['pattern'])
      'this search pattern targets a dayNN folder.'
    elsif day_reference?(command)
      'this shell command names a dayNN folder.'
    end
  end

  def paths
    PATH_KEYS.flat_map { |key| [tool_input[key], tool_info[key]] }.grep(String)
  end

  def command
    tool_input['command'] || tool_info['command_line']
  end

  def day_folder?(path)
    top_level = Pathname.new(path)
      .expand_path(ROOT)
      .relative_path_from(ROOT)
      .each_filename
      .first

    DAY_FOLDER.match?(top_level.to_s)
  end

  def day_reference?(text)
    DAY_REFERENCE.match?(text.to_s)
  end

  def blocked_message(reason)
    <<~MESSAGE
      BLOCKED by aoc-integrity (aoc2026/AGENTS.md): #{reason}
      The dayNN folders belong to the owner and no agent may read or modify them.
      Ask the owner to paste any content you need.
    MESSAGE
  end
end

AocIntegrity.run($stdin.read) if $PROGRAM_NAME == __FILE__
